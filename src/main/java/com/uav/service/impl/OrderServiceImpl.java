package com.uav.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.common.Checks;
import com.uav.common.Codes;
import com.uav.common.Geo;
import com.uav.common.NotFoundException;
import com.uav.dao.DroneDao;
import com.uav.dao.MissionDao;
import com.uav.dao.OrderDao;
import com.uav.dao.PlaceDao;
import com.uav.dao.ZoneDao;
import com.uav.entity.Drone;
import com.uav.entity.Finding;
import com.uav.entity.Mission;
import com.uav.entity.Place;
import com.uav.entity.ServiceOrder;
import com.uav.entity.User;
import com.uav.entity.Weather;
import com.uav.service.MissionService;
import com.uav.service.NoticeService;
import com.uav.service.OrderService;
import com.uav.service.PlaceService;
import com.uav.sim.PathPlanner;
import com.uav.sim.Plan;
import com.uav.sim.Risk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {
    static final int MAX_WEIGHT = 2700;

    private final SecureRandom rnd = new SecureRandom();

    @Autowired
    private OrderDao dao;
    @Autowired
    private PlaceDao placeDao;
    @Autowired
    private DroneDao droneDao;
    @Autowired
    private MissionDao missionDao;
    @Autowired
    private ZoneDao zoneDao;
    @Autowired
    private PathPlanner planner;
    @Autowired
    private Assessor assessor;
    @Autowired
    private Codes codes;
    @Autowired
    private MissionService missions;
    @Autowired
    private NoticeService notices;

    @Override
    public List<Item> catalog(User u) {
        return CATALOG.stream().filter(i -> !i.teacher() || u.isTeacher() && !u.isPending()).toList();
    }

    private static Item item(String category) {
        return CATALOG.stream().filter(i -> i.category().equals(category)).findFirst()
                .orElseThrow(() -> new BizException("请选择要配送的物品类别"));
    }

    @Override
    public List<Place> canteens() {
        return placeDao.find(null, "食堂");
    }

    @Override
    @Log("提交配送申请")
    @Transactional
    public void submit(ServiceOrder o, User u) {
        if (!"STUDENT".equals(u.getRole()) && !u.isTeacher()) {
            throw new BizException("只有师生账号可以申请配送");
        }
        Item it = item(o.getCategory());
        if (!catalog(u).contains(it)) {
            throw new BizException(u.isPending() ? "教师身份还没核对，核对后才能申请" + it.category()
                    : it.category() + "只有教师可以申请，学生遇到急救情况请用“上报问题”选人员受伤");
        }
        Checks.text(o.getItem(), 128, "请写清楚要送什么，最多 128 个字");
        o.setItem(o.getItem().trim());
        if (o.getWeightG() == null) {
            o.setWeightG(it.weight());
        }
        if (o.getWeightG() <= 0 || o.getWeightG() > MAX_WEIGHT) {
            throw new BizException("重量要在 1 到 2700 克之间，配送机最多吊运 2700 克");
        }
        Place target = o.getPlaceId() == null ? null : placeDao.get(o.getPlaceId());
        if (target == null || !PlaceService.targetTypes(u.getRole()).contains(target.getType())) {
            throw new BizException("请选择送达地点，" + (u.isTeacher() ? "教师" : "学生") + "可以送到"
                    + String.join("、", PlaceService.targetTypes(u.getRole())));
        }
        if (Checks.blank(o.getRemark())) {
            o.setRemark(null);
        }
        o.setUserId(u.getId());
        o.setPickupId(pickup(it, o.getPickupId()).getId());
        o.setTargetLng(null);
        o.setTargetLat(null);
        o.setUrgent(it.urgent());
        o.setDept(it.dept());
        o.setStatus(it.urgent() ? "QUEUED" : "SUBMITTED");
        o.setFindingId(null);
        o.setStaffId(null);
        o.setCode(codes.next("D", dao::lastSeq));
        dao.insert(o);
        String text = (it.urgent() ? "紧急：" : "新的") + it.category() + "单 " + o.getCode() + "，" + o.getItem()
                + "，送到 " + target.getName() + "，申请人 " + u.getRealName();
        notices.toDept(it.dept(), text, "/orders/" + o.getId());
        if (it.urgent()) {
            Choice c = settle(o.getId(), u.getId());
            if (c.drone() == null) {
                notices.toDept(it.dept(), o.getCode() + " 派不出：" + c.why() + "。请到服务单页紧急改派",
                        "/orders/" + o.getId());
            }
        }
    }

    private Place pickup(Item it, Integer chosen) {
        if (it.pickup() != null) {
            Place p = placeDao.byName(it.pickup());
            if (p == null) {
                throw new BizException("地点库里没有取货点 " + it.pickup());
            }
            return p;
        }
        Place p = chosen == null ? null : placeDao.get(chosen);
        if (p == null || !"食堂".equals(p.getType())) {
            throw new BizException("请选择从哪个饭堂取餐");
        }
        return p;
    }

    @Override
    public List<ServiceOrder> mine(int userId) {
        return dao.mine(userId);
    }

    @Override
    public ServiceOrder mine(int id, int userId) {
        ServiceOrder o = get(id);
        if (o.getUserId() != userId) {
            throw new NotFoundException("找不到这张服务单");
        }
        return o;
    }

    @Override
    public ServiceOrder get(int id) {
        ServiceOrder o = dao.get(id);
        if (o == null) {
            throw new NotFoundException("找不到这张服务单");
        }
        return o;
    }

    @Override
    public int ahead(int id) {
        return dao.ahead(id);
    }

    @Override
    public PageInfo<ServiceOrder> page(String status, String category, String dept, String kw, int page) {
        PageHelper.startPage(page, 10);
        return new PageInfo<>(dao.find(status, category, dept, kw));
    }

    @Override
    @Log("受理服务单")
    @Transactional
    public void accept(int id, User staff) {
        ServiceOrder o = take(id, staff);
        if (dao.accept(id, staff.getId()) == 0) {
            throw new BizException(o.getCode() + ("SUBMITTED".equals(o.getStatus()) ? " 刚被别人受理了"
                    : " 当前" + o.getStatusName() + "，不用再受理"));
        }
        Choice c = settle(id, staff.getId());
        if (c.drone() == null) {
            notices.send(o.getUserId(), "你的" + o.getCategory() + "单 " + o.getCode() + " 已受理，" + c.why() + "，"
                    + queue(id) + "，有空闲无人机就自动安排", "/me/orders/" + id);
        }
    }

    private Choice settle(int id, int userId) {
        ServiceOrder o = get(id);
        Choice c = choose(o);
        if (c.drone() != null) {
            if (bind(o, c, userId)) {
                return c;
            }
            c = new Choice(null, null, null, c.drone().getCode() + " 刚被占用", c.notes());
        }
        dao.note(id, c.why());
        return c;
    }

    private String queue(int id) {
        int n = dao.ahead(id);
        return n == 0 ? "前面没有其他单" : "前面还有 " + n + " 单在排队";
    }

    @Override
    @Log("退回服务单")
    @Transactional
    public void reject(int id, String note, User staff) {
        ServiceOrder o = take(id, staff);
        Checks.text(note, 255, "请写明不受理的原因，最多 255 个字，申请人会看到");
        if (dao.reject(id, staff.getId(), note.trim()) == 0) {
            throw new BizException(o.getCode() + " 当前" + o.getStatusName() + "，待起飞的要先撤回派单");
        }
        notices.send(o.getUserId(), "你的" + o.getCategory() + "单 " + o.getCode() + " 未受理：" + note.trim(),
                "/me/orders/" + id);
    }

    @Override
    public Choice preview(int id) {
        ServiceOrder o = get(id);
        return "SUBMITTED".equals(o.getStatus()) || "QUEUED".equals(o.getStatus()) ? choose(o) : null;
    }

    @Override
    @Log("派机")
    @Transactional
    public void assign(int id, User staff) {
        ServiceOrder o = take(id, staff);
        if (!"QUEUED".equals(o.getStatus())) {
            throw new BizException("只有排队中的服务单可以派机，" + o.getCode() + " 当前" + o.getStatusName());
        }
        Choice c = choose(o);
        if (c.drone() == null) {
            throw new BizException(c.why() + (c.notes().isEmpty() ? "" : "。" + String.join("；", c.notes())));
        }
        if (!bind(o, c, staff.getId())) {
            throw new BizException(c.drone().getCode() + " 刚被占用，请重新派机");
        }
    }

    @Override
    public List<Integer> waiting() {
        return droneDao.idle("DELIVERY", 0).isEmpty() ? List.of() : dao.waiting();
    }

    @Override
    @Transactional
    public boolean dispatch(int id) {
        ServiceOrder o = get(id);
        if (!"QUEUED".equals(o.getStatus()) || o.getHold()) {
            return false;
        }
        Choice c = settle(id, o.getStaffId() != null ? o.getStaffId() : o.getUserId());
        if (c.drone() == null) {
            return false;
        }
        notices.toDept(o.getDept(), o.getCode() + " 自动派了 " + c.drone().getCode() + "，请到 " + o.getPickupName()
                + " 备货，备好后起飞", "/orders/" + id);
        return true;
    }

    @Override
    @Log("撤回派单")
    @Transactional
    public void unassign(int id, User staff) {
        ServiceOrder o = take(id, staff);
        if (!"ASSIGNED".equals(o.getStatus())) {
            throw new BizException("只有待起飞的服务单可以撤回派单");
        }
        release(o);
        notices.send(o.getUserId(), "你的" + o.getCategory() + "单 " + o.getCode() + " 派单已撤回，等值班员重新派机",
                "/me/orders/" + id);
    }

    @Override
    @Log("配送起飞")
    @Transactional
    public void takeoff(int id, User staff) {
        ServiceOrder o = take(id, staff);
        if (!"ASSIGNED".equals(o.getStatus())) {
            throw new BizException("只有待起飞的服务单可以起飞，" + o.getCode() + " 当前" + o.getStatusName());
        }
        Risk r = missions.launch(o.getMissionId(), staff.getId());
        if (dao.takeoff(id) == 0) {
            throw new BizException(o.getCode() + " 状态已变，请刷新");
        }
        notices.send(o.getUserId(), "你的" + o.getCategory() + "单 " + o.getCode() + " 已由 " + o.getDroneCode()
                + " 起飞，预计 " + r.getMinutes() + " 分钟内送到", "/me/orders/" + id);
    }

    @Override
    public List<Option> options(int id) {
        ServiceOrder u = get(id);
        List<Option> list = new ArrayList<>();
        if (!u.getUrgent() || !"QUEUED".equals(u.getStatus())) {
            return list;
        }
        for (ServiceOrder v : dao.preemptable()) {
            Mission m = missionDao.get(v.getMissionId());
            Drone d = droneDao.get(m.getDroneId());
            if (d.getModel().getMaxPayloadG() < u.getWeightG()) {
                continue;
            }
            try {
                Plan p = route(d, u, null);
                Risk r = assessor.assess(p, d, MissionService.SPEED, MissionService.ALT, seed(u, d));
                if (!r.isRejected()) {
                    list.add(new Option(v, d, r));
                }
            } catch (BizException ignored) {
            }
        }
        list.sort((a, b) -> Double.compare(a.risk().getSeconds(), b.risk().getSeconds()));
        return list;
    }

    @Override
    @Log("紧急改派")
    @Transactional
    public void preempt(int id, int victimId, String reason, User staff) {
        ServiceOrder u = take(id, staff);
        if (!u.getUrgent() || !"QUEUED".equals(u.getStatus())) {
            throw new BizException("只有排队中的紧急单可以改派");
        }
        Checks.text(reason, 200, "请写明已和哪位值班人员沟通、为什么要改派，最多 200 个字");
        ServiceOrder v = get(victimId);
        if (!"ASSIGNED".equals(v.getStatus()) || v.getUrgent() || !"PENDING".equals(v.getMissionStatus())) {
            throw new BizException(v.getCode() + " 已经起飞或状态已变，不能改派，在飞的配送不打断");
        }
        Mission m = missionDao.get(v.getMissionId());
        Drone d = droneDao.get(m.getDroneId());
        if (d.getModel().getMaxPayloadG() < u.getWeightG()) {
            throw new BizException(d.getCode() + " 载重不够");
        }
        String why = "让急救单 " + u.getCode() + " 先飞，顺延配送。" + reason.trim();
        if (dao.requeue(v.getId(), false, why) == 0) {
            throw new BizException(v.getCode() + " 状态已变，请刷新");
        }
        missionDao.delete(m.getId());
        if (droneDao.unreserve(d.getId()) == 0) {
            throw new BizException(d.getCode() + " 状态已变，请刷新");
        }
        Plan p = route(d, u, null);
        Risk r = assessor.assess(p, d, MissionService.SPEED, MissionService.ALT, seed(u, d));
        if (r.isRejected()) {
            throw new BizException(d.getCode() + " 送这张急救单不建议起飞：" + String.join("；", r.getReasons()));
        }
        if (!bind(u, new Choice(d, p, r, null, List.of()), staff.getId())) {
            throw new BizException(d.getCode() + " 刚被占用，请重试");
        }
        notices.send(v.getUserId(), "你的" + v.getCategory() + "单 " + v.getCode() + " 因为急救物资要先送，顺延配送，"
                + "已回到排队队列，排在普通单前面，有空闲无人机就自动安排", "/me/orders/" + v.getId());
        notices.toDept(v.getDept(), "急救单 " + u.getCode() + " 借用了 " + d.getCode() + "，" + v.getCode()
                + " 已退回排队，有空闲配送机会自动派。改派说明：" + reason.trim(), "/orders/" + v.getId());
    }

    @Override
    @Log("取消服务单")
    @Transactional
    public void cancel(int id, User u) {
        ServiceOrder o = mine(id, u.getId());
        if ("DELIVERING".equals(o.getStatus())) {
            throw new BizException("无人机已经起飞，不能取消");
        }
        if ("ASSIGNED".equals(o.getStatus())) {
            release(o);
        }
        if (dao.cancel(id, "申请人取消") == 0) {
            throw new BizException(o.getCode() + " 当前" + o.getStatusName() + "，不能取消");
        }
        if (!"SUBMITTED".equals(o.getStatus())) {
            notices.toDept(o.getDept(), o.getCode() + " 已被申请人取消", "/orders/" + id);
        }
    }

    @Override
    @Log("确认签收")
    public void receive(int id, User u) {
        ServiceOrder o = mine(id, u.getId());
        if (dao.receive(id, u.getId()) == 0) {
            throw new BizException(o.getCode() + " 当前" + o.getStatusName() + "，送达后才能签收");
        }
    }

    @Override
    @Transactional
    public ServiceOrder aid(Finding f, String category, User staff) {
        Item it = item(category);
        if (!it.urgent()) {
            throw new BizException("只能派送急救包或 AED");
        }
        ServiceOrder o = new ServiceOrder();
        o.setUserId(f.getReporterId());
        o.setCategory(category);
        o.setItem(category + "，送往上报的" + f.getCategory() + "现场");
        o.setWeightG(it.weight());
        o.setPickupId(pickup(it, null).getId());
        o.setTargetLng(f.getLng());
        o.setTargetLat(f.getLat());
        o.setUrgent(true);
        o.setDept(it.dept());
        o.setStatus("QUEUED");
        o.setFindingId(f.getId());
        o.setStaffId(staff.getId());
        o.setRemark("由上报 #" + f.getId() + " 派送");
        o.setCode(codes.next("D", dao::lastSeq));
        dao.insert(o);
        settle(o.getId(), staff.getId());
        notices.send(f.getReporterId(), "校医室已安排无人机把" + category + "送到你上报的位置，请留意上空，安排人在空地接应",
                "/me/orders/" + o.getId());
        return dao.get(o.getId());
    }

    @Override
    public List<ServiceOrder> byFinding(int findingId) {
        return dao.byFinding(findingId);
    }

    @Override
    @Transactional
    public void delivered(int missionId) {
        ServiceOrder o = dao.byMission(missionId);
        if (o == null || dao.delivered(o.getId()) == 0) {
            return;
        }
        String text = o.getPlaceId() == null
                ? "你的" + o.getCategory() + "单 " + o.getCode() + " 已吊放到现场"
                : "你的" + o.getCategory() + "单 " + o.getCode() + " 已送到 " + o.getPlaceName() + " 接驳柜，取件码 "
                + o.getPickupCode() + "，取到后请点确认签收";
        notices.send(o.getUserId(), text, "/me/orders/" + o.getId());
    }

    @Override
    public void undelivered(int missionId) {
        ServiceOrder o = dao.byMission(missionId);
        if (o == null) {
            return;
        }
        notices.send(o.getUserId(), "无人机到达 " + o.getTargetName() + " 时接驳柜旁人多，等候并转到备用点后仍不安全，"
                + "货物正在带回，落地后等值班员重新派机", "/me/orders/" + o.getId());
    }

    @Override
    public void landed(int missionId, String reason) {
        ServiceOrder o = dao.byMission(missionId);
        if (o == null || !"DELIVERING".equals(o.getStatus())) {
            return;
        }
        String why = reason == null || reason.isBlank() ? "投放点人多没能投放，货物已带回"
                : "配送途中返航（" + reason + "），货物已带回";
        dao.requeue(o.getId(), true, why);
        notices.send(o.getUserId(), "你的" + o.getCategory() + "单 " + o.getCode() + " " + why + "，已回到排队队列",
                "/me/orders/" + o.getId());
        notices.toDept(o.getDept(), o.getCode() + " " + why + "，请重新派机", "/orders/" + o.getId());
    }

    private Choice choose(ServiceOrder o) {
        List<Drone> idle = droneDao.idle("DELIVERY", o.getWeightG());
        if (idle.isEmpty()) {
            return new Choice(null, null, null, "没有空闲的配送无人机" + (o.getUrgent() ? "，可以紧急改派" : ""),
                    List.of());
        }
        List<String> notes = new ArrayList<>();
        Choice best = null;
        for (Drone d : idle) {
            try {
                Plan p = route(d, o, null);
                Risk r = assessor.assess(p, d, MissionService.SPEED, MissionService.ALT, seed(o, d));
                notes.add(d.getCode() + " " + r.getVerdict() + "，约 " + r.getMinutes() + " 分钟");
                if (!r.isRejected() && (best == null || r.getSeconds() < best.risk().getSeconds())) {
                    best = new Choice(d, p, r, null, notes);
                }
            } catch (BizException e) {
                notes.add(d.getCode() + " " + e.getMessage());
            }
        }
        return best != null ? best : new Choice(null, null, null, "空闲的配送无人机都不建议起飞", notes);
    }

    private boolean bind(ServiceOrder o, Choice c, int userId) {
        Drone d = c.drone();
        if (droneDao.reserve(d.getId()) == 0) {
            return false;
        }
        Plan p = c.plan();
        try {
            Plan fine = route(d, o, c.risk().getWeather());
            Risk r = assessor.assess(fine, d, MissionService.SPEED, MissionService.ALT, seed(o, d));
            if (!r.isRejected()) {
                p = fine;
            }
        } catch (BizException ignored) {
        }
        int mid = missions.adhoc("DELIVERY", "配送 " + o.getCode() + " " + o.getCategory(), d, p, o.getId(), userId);
        if (dao.assign(o.getId(), mid, String.format("%04d", rnd.nextInt(10000))) == 0) {
            throw new BizException(o.getCode() + " 已经不在排队中");
        }
        notices.send(o.getUserId(), "你的" + o.getCategory() + "单 " + o.getCode() + " 已安排无人机 " + d.getCode()
                + "，货备好后起飞", "/me/orders/" + o.getId());
        return true;
    }

    private void release(ServiceOrder o) {
        Mission m = missionDao.get(o.getMissionId());
        if (m == null || !"PENDING".equals(m.getStatus())) {
            throw new BizException("无人机已经起飞，不能撤回");
        }
        if (dao.unassign(o.getId()) == 0) {
            throw new BizException(o.getCode() + " 状态已变，请刷新");
        }
        missionDao.delete(m.getId());
        droneDao.unreserve(m.getDroneId());
    }

    private Plan route(Drone d, ServiceOrder o, Weather w) {
        double[][] zs = PathPlanner.zones(zoneDao.enabled());
        double[] home = {Geo.x(d.getHomeLng()), Geo.y(d.getHomeLat())};
        Place pk = placeDao.get(o.getPickupId());
        double[] pickup = {Geo.x(pk.getLng()), Geo.y(pk.getLat())};
        double[] target = PathPlanner.outside(new double[]{Geo.x(o.getTargetLng()), Geo.y(o.getTargetLat())}, zs);
        Place pl = o.getPlaceId() == null ? null : placeDao.get(o.getPlaceId());
        List<double[]> detour = pl == null || pl.getBackupLng() == null ? null
                : List.of(target, new double[]{Geo.x(pl.getBackupLng()), Geo.y(pl.getBackupLat())});
        List<Plan.Stop> stops = Arrays.asList(null, new Plan.Stop("LOAD", pk.getType(), false, null),
                new Plan.Stop("DROP", pl == null ? null : pl.getType(), Boolean.TRUE.equals(o.getUrgent()), detour), null);
        return planner.route(List.of(home, pickup, target, home), stops, zs, w, MissionService.SPEED,
                MissionService.ALT, w != null);
    }

    private ServiceOrder take(int id, User staff) {
        ServiceOrder o = get(id);
        if (!staff.isAdmin() && !("OPERATOR".equals(staff.getRole()) && o.getDept().equals(staff.getDept()))) {
            throw new BizException(o.getCode() + " 归" + o.getDept() + "处理，你没有权限操作");
        }
        notices.seen(null, "/orders/" + id);
        return o;
    }

    private static long seed(ServiceOrder o, Drone d) {
        return o.getId() * 100003L + d.getId() * 1009L;
    }
}
