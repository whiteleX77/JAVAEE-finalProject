package com.uav.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.common.Checks;
import com.uav.common.Geo;
import com.uav.common.NotFoundException;
import com.uav.dao.DroneDao;
import com.uav.dao.FindingDao;
import com.uav.dao.MissionDao;
import com.uav.dao.ZoneDao;
import com.uav.entity.Drone;
import com.uav.entity.Finding;
import com.uav.entity.Mission;
import com.uav.entity.ServiceOrder;
import com.uav.entity.User;
import com.uav.service.FileService;
import com.uav.service.FindingService;
import com.uav.service.MissionService;
import com.uav.service.NoticeService;
import com.uav.service.OrderService;
import com.uav.sim.PathPlanner;
import com.uav.sim.Plan;
import com.uav.sim.Risk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class FindingServiceImpl implements FindingService {
    private static final Map<String, String[]> FLOW = Map.of(
            "start", new String[]{"NEW", "DOING"},
            "done", new String[]{"DOING", "DONE"},
            "check", new String[]{"DONE", "CHECKED"},
            "reject", new String[]{"DONE", "DOING"});
    private static final Set<String> SERIOUS = Set.of("人员受伤", "消防隐患");

    @Autowired
    private FindingDao dao;
    @Autowired
    private MissionDao missionDao;
    @Autowired
    private DroneDao droneDao;
    @Autowired
    private ZoneDao zoneDao;
    @Autowired
    private FileService files;
    @Autowired
    private PathPlanner planner;
    @Autowired
    private Assessor assessor;
    @Autowired
    private MissionService missions;
    @Autowired
    private OrderService orders;
    @Autowired
    private NoticeService notices;

    @Override
    public PageInfo<Finding> page(String category, String status, String dept, String source, int page) {
        PageHelper.startPage(page, 8);
        return new PageInfo<>(dao.find(category, status, dept, null, source, null));
    }

    @Override
    public List<Finding> all(String category, String status, String dept) {
        return dao.find(category, status, dept, null, null, null);
    }

    @Override
    public List<Finding> byMission(int missionId) {
        return dao.find(null, null, null, missionId, null, null);
    }

    @Override
    public List<Finding> mine(int userId) {
        return dao.find(null, null, null, null, "PUBLIC", userId);
    }

    @Override
    public Finding mine(int id, int userId) {
        Finding f = get(id);
        if (f.getReporterId() != userId) {
            throw new NotFoundException("找不到这条上报");
        }
        return f;
    }

    @Override
    public Finding get(int id) {
        Finding f = dao.get(id);
        if (f == null) {
            throw new NotFoundException("找不到这条记录");
        }
        return f;
    }

    @Override
    @Log("上报巡检发现")
    @Transactional
    public void report(Finding f, MultipartFile photo, int userId) {
        patrol(f);
        f.setSource("DRONE");
        f.setPhoto(photo == null || photo.isEmpty() ? null : files.save(photo));
        f.setReporterId(userId);
        dao.insert(f);
        notices.toDept(f.getDept(), "新的巡检发现：" + f.getCategory() + "，" + f.getDescription(), "/findings/" + f.getId());
    }

    @Override
    @Log("师生上报问题")
    @Transactional
    public void submit(Finding f, MultipartFile photo, User u) {
        Checks.oneOf(PUBLIC_CATEGORIES, f.getCategory(), "请选择问题类型");
        check(f);
        f.setSource("PUBLIC");
        f.setMissionId(null);
        f.setDept(ROUTING.get(f.getCategory()));
        f.setUrgent(f.getUrgent() || SERIOUS.contains(f.getCategory()));
        f.setPhoto(photo == null || photo.isEmpty() ? null : files.save(photo));
        f.setReporterId(u.getId());
        dao.insert(f);
        notices.toDept(f.getDept(), (f.getUrgent() ? "紧急上报：" : "新上报：") + f.getCategory() + "，"
                + f.getDescription() + "，上报人 " + u.getRealName() + (u.getPhone() == null ? "" : " " + u.getPhone()),
                "/findings/" + f.getId());
    }

    @Override
    @Log("修改巡检发现")
    public void update(Finding f, MultipartFile photo) {
        Finding old = get(f.getId());
        if (!"NEW".equals(old.getStatus()) || old.isPublic()) {
            throw new BizException("这条记录已经开始处理或是师生上报的，不能再修改");
        }
        patrol(f);
        f.setPhoto(photo == null || photo.isEmpty() ? old.getPhoto() : files.save(photo));
        if (dao.update(f) == 0) {
            throw new BizException("这条发现已经开始处理，不能再修改");
        }
    }

    @Override
    @Log("删除巡检发现")
    public void delete(int id) {
        Finding f = get(id);
        if (dao.delete(id) == 0) {
            throw new BizException("这条记录当前是" + f.getStatusName() + "，只有没开始处理的可以删除");
        }
    }

    @Override
    @Log("流转巡检发现")
    @Transactional
    public void move(int id, String action, String note, User staff) {
        String[] step = FLOW.get(action);
        if (step == null) {
            throw new BizException("未知操作：" + action);
        }
        Finding f = take(id, staff);
        if ("start".equals(action) && f.isPublic()) {
            throw new BizException("师生上报的问题要先核实，再开始处理");
        }
        if ("done".equals(action) || "reject".equals(action)) {
            Checks.text(note, 255, "请写一句说明，最多 255 个字");
        }
        if (dao.move(id, step[0], step[1], note) == 0) {
            throw new BizException("这条记录当前是" + f.getStatusName() + "，不能进行这个操作");
        }
        if ("done".equals(action)) {
            notices.toAdmins(f.getDept() + "处理完了 #" + id + " " + f.getCategory() + "，请复核：" + note.trim(),
                    "/findings/" + id);
            if (f.isPublic()) {
                notices.send(f.getReporterId(), "你上报的" + f.getCategory() + "已处理完：" + note.trim() + "。欢迎评价",
                        "/me/reports/" + id);
            }
        }
        if ("reject".equals(action)) {
            notices.toDept(f.getDept(), "#" + id + " " + f.getCategory() + " 复核没通过，退回重做：" + note.trim(),
                    "/findings/" + id);
        }
    }

    @Override
    @Log("派无人机核实")
    @Transactional
    public Mission verify(int id, User staff) {
        Finding f = take(id, staff);
        if (!f.isPublic() || !"NEW".equals(f.getStatus())) {
            throw new BizException("只有待核实的师生上报可以派无人机核实");
        }
        double[][] zs = PathPlanner.zones(zoneDao.enabled());
        double[] site = PathPlanner.outside(new double[]{Geo.x(f.getLng()), Geo.y(f.getLat())}, zs);
        List<String> notes = new ArrayList<>();
        Drone pick = null;
        Plan best = null;
        double fastest = Double.MAX_VALUE;
        for (Drone d : droneDao.idle("PATROL", 0)) {
            try {
                double[] home = {Geo.x(d.getHomeLng()), Geo.y(d.getHomeLat())};
                Plan p = planner.route(List.of(home, site, home),
                        Arrays.asList(null, new Plan.Stop("LOOK", null, false, null), null), zs, null,
                        MissionService.SPEED, MissionService.ALT, false);
                Risk r = assessor.assess(p, d, MissionService.SPEED, MissionService.ALT,
                        id * 100003L + d.getId() * 1009L);
                if (r.isRejected()) {
                    notes.add(d.getCode() + " 不建议起飞");
                } else if (r.getSeconds() < fastest) {
                    fastest = r.getSeconds();
                    pick = d;
                    best = p;
                }
            } catch (BizException e) {
                notes.add(d.getCode() + " " + e.getMessage());
            }
        }
        if (pick == null) {
            throw new BizException("没有能起飞的巡检无人机" + (notes.isEmpty() ? "" : "（" + String.join("，", notes) + "）")
                    + "，请电话联系上报人或派人到现场核实");
        }
        int mid = missions.adhoc("VERIFY", "核实上报 #" + id + " " + f.getCategory(), pick, best, null,
                staff.getId());
        if (dao.verifying(id, mid) == 0) {
            throw new BizException("这条上报状态已变，请刷新");
        }
        missions.launch(mid, staff.getId());
        notices.send(f.getReporterId(), "你上报的" + f.getCategory() + "已派无人机 " + pick.getCode() + " 去现场核实",
                "/me/reports/" + id);
        return missions.get(mid);
    }

    @Override
    @Log("核实上报")
    @Transactional
    public void judge(int id, boolean real, String note, User staff) {
        Finding f = take(id, staff);
        Checks.text(note, 255, "请写一句核实说明，最多 255 个字，上报人会看到");
        if (dao.judge(id, real, real && SERIOUS.contains(f.getCategory()), note.trim()) == 0) {
            throw new BizException("这条上报当前是" + f.getStatusName() + "，不用再核实");
        }
        notices.send(f.getReporterId(), real ? "你上报的" + f.getCategory() + "已核实，" + f.getDept() + "正在处理"
                : "你上报的" + f.getCategory() + "核实后不属实：" + note.trim(), "/me/reports/" + id);
    }

    @Override
    @Log("派送急救物资")
    @Transactional
    public ServiceOrder aid(int id, String category, User staff) {
        Finding f = take(id, staff);
        if (!"人员受伤".equals(f.getCategory())) {
            throw new BizException("只有人员受伤的上报可以派送急救包或 AED");
        }
        if (!Set.of("NEW", "VERIFYING", "DOING").contains(f.getStatus())) {
            throw new BizException("这条上报当前是" + f.getStatusName() + "，不能再派送");
        }
        for (ServiceOrder o : orders.byFinding(id)) {
            if (o.isOpen() && o.getCategory().equals(category)) {
                throw new BizException("已经有一张" + category + "单 " + o.getCode() + " 在处理，不用重复派送");
            }
        }
        if (!"DOING".equals(f.getStatus()) && dao.judge(id, true, true, "校医室确认有人受伤，派送" + category) == 0) {
            throw new BizException("这条上报状态已变，请刷新");
        }
        return orders.aid(f, category, staff);
    }

    @Override
    public void arrived(int missionId) {
        if (dao.arrived(missionId) == 0) {
            return;
        }
        Finding f = dao.byVerify(missionId);
        notices.toDept(f.getDept(), f.getVerifyDrone() + " 已到达上报现场上空，请核实：" + f.getCategory() + "，"
                + f.getDescription(), "/findings/" + f.getId());
    }

    @Override
    public void landed(int missionId) {
        if (dao.unverify(missionId, "核实无人机没到现场就返航，请重新派机或人工核实") == 0) {
            return;
        }
        Finding f = dao.byVerify(missionId);
        notices.toDept(f.getDept(), "上报 #" + f.getId() + " 的核实无人机没到现场就返航了，请重新派机或人工核实",
                "/findings/" + f.getId());
    }

    private Finding take(int id, User staff) {
        Finding f = get(id);
        if (!staff.isAdmin() && !("OPERATOR".equals(staff.getRole()) && f.getDept().equals(staff.getDept()))) {
            throw new BizException("这条上报归" + f.getDept() + "处理，你没有权限操作");
        }
        notices.seen(null, "/findings/" + id);
        return f;
    }

    private void patrol(Finding f) {
        Mission m = f.getMissionId() == null ? null : missionDao.get(f.getMissionId());
        if (m == null || "PENDING".equals(m.getStatus())) {
            throw new BizException("请选择一个已经起飞过的任务");
        }
        Checks.oneOf(CATEGORIES, f.getCategory(), "请选择问题类型和责任部门");
        Checks.oneOf(DEPTS, f.getDept(), "请选择问题类型和责任部门");
        check(f);
    }

    private void check(Finding f) {
        Checks.text(f.getDescription(), 255, "请写一句问题描述，最多 255 个字");
        if (f.getLng() == null || f.getLat() == null || !Geo.onMap(f.getLng(), f.getLat())) {
            throw new BizException("请在地图上点出问题位置");
        }
        if (f.getUrgent() == null) {
            f.setUrgent(false);
        }
    }
}
