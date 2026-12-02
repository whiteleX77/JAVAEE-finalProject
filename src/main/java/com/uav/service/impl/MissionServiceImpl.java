package com.uav.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.common.Geo;
import com.uav.common.NotFoundException;
import com.uav.dao.AlertDao;
import com.uav.dao.DroneDao;
import com.uav.dao.EventDao;
import com.uav.dao.MissionDao;
import com.uav.dao.RouteDao;
import com.uav.dao.TelemetryDao;
import com.uav.dao.WeatherDao;
import com.uav.entity.Alert;
import com.uav.entity.Drone;
import com.uav.entity.FlightEvent;
import com.uav.entity.Mission;
import com.uav.entity.Route;
import com.uav.entity.Telemetry;
import com.uav.entity.Weather;
import com.uav.service.FindingService;
import com.uav.service.MissionService;
import com.uav.service.OrderService;
import com.uav.sim.FlightPath;
import com.uav.sim.FlightSimulator;
import com.uav.sim.FlightView;
import com.uav.sim.Plan;
import com.uav.sim.Replay;
import com.uav.sim.Risk;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

@Service
public class MissionServiceImpl implements MissionService {
    @Autowired
    private MissionDao dao;
    @Autowired
    private DroneDao droneDao;
    @Autowired
    private RouteDao routeDao;
    @Autowired
    private WeatherDao weatherDao;
    @Autowired
    private TelemetryDao telemetryDao;
    @Autowired
    private EventDao eventDao;
    @Autowired
    private AlertDao alertDao;
    @Autowired
    private Assessor assessor;
    @Autowired
    private FlightSimulator simulator;
    @Autowired
    @Lazy
    private OrderService orders;
    @Autowired
    @Lazy
    private FindingService findings;

    @Override
    public PageInfo<Mission> page(String kw, String status, Integer droneId, String type, int page) {
        PageHelper.startPage(page, 10);
        return new PageInfo<>(dao.find(kw, status, droneId, type));
    }

    @Override
    public Mission get(int id) {
        Mission m = dao.get(id);
        if (m == null) {
            throw new NotFoundException("找不到这个任务");
        }
        return m;
    }

    @Override
    public Plan plan(Mission m) {
        return m.getPath() != null ? Plan.parse(m.getPath())
                : Plan.of(FlightPath.of(routeDao.get(m.getRouteId()), droneDao.get(m.getDroneId())));
    }

    @Override
    public List<Drone> drones() {
        return droneDao.usable();
    }

    @Override
    public List<Telemetry> track(int id) {
        return telemetryDao.byMission(id);
    }

    @Override
    public List<FlightView> flights() {
        simulator.sync();
        return simulator.snapshot();
    }

    @Override
    public List<Mission> flown() {
        return dao.flown();
    }

    @Override
    public Risk assess(int routeId, int droneId) {
        Route r = routeDao.get(routeId);
        Drone d = droneDao.get(droneId);
        if (r == null || d == null) {
            throw new BizException("航线或无人机不存在");
        }
        return assessor.assess(Plan.of(FlightPath.of(r, d)), d, r.getSpeed(), r.getAltitude(),
                routeId * 100003L + droneId * 1009L);
    }

    @Override
    public Risk assess(Mission m) {
        Drone d = droneDao.get(m.getDroneId());
        Weather fixed = m.getWeatherId() == null ? null : weatherDao.get(m.getWeatherId());
        fill(m);
        return assessor.assess(plan(m), d, m.getSpeed(), m.getAltitude(), m.getId() * 100003L + d.getId() * 1009L,
                fixed);
    }

    private void fill(Mission m) {
        if (m.getSpeed() == null) {
            Route r = routeDao.get(m.getRouteId());
            m.setSpeed(r.getSpeed());
            m.setAltitude(r.getAltitude());
        }
    }

    @Override
    @Log("创建任务")
    public void create(Mission m, int userId) {
        if (m.getRouteId() == null || routeDao.get(m.getRouteId()) == null) {
            throw new BizException("请选择航线");
        }
        Drone d = m.getDroneId() == null ? null : droneDao.get(m.getDroneId());
        if (d == null || "RETIRED".equals(d.getStatus())) {
            throw new BizException("请选择一架没有退役的无人机");
        }
        if (m.getPlanTime() == null) {
            throw new BizException("请填写计划起飞时间");
        }
        m.setType("PATROL");
        m.setTitle(null);
        m.setPath(null);
        m.setCode(nextCode());
        m.setUserId(userId);
        dao.insert(m);
    }

    @Override
    @Log("派发任务")
    @Transactional
    public void start(int id, int userId) {
        Mission m = get(id);
        if ("DELIVERY".equals(m.getType())) {
            throw new BizException(m.getCode() + " 是配送任务，请在服务单里装货起飞");
        }
        if ("VERIFY".equals(m.getType())) {
            throw new BizException(m.getCode() + " 是核实任务，派机时已经起飞");
        }
        launch(id, userId);
    }

    @Override
    @Transactional
    public Risk launch(int id, int userId) {
        Mission m = get(id);
        if (!"PENDING".equals(m.getStatus())) {
            throw new BizException("任务 " + m.getCode() + " 不是待执行状态");
        }
        Drone d = droneDao.get(m.getDroneId());
        Plan p = plan(m);
        fill(m);
        Risk risk = assessor.assess(p, d, m.getSpeed(), m.getAltitude(), id * 100003L + d.getId() * 1009L);
        if (risk.isRejected()) {
            throw new BizException("风扰评估结论为不建议起飞：" + String.join("；", risk.getReasons()));
        }
        Weather w = risk.getWeather();
        if (w.getId() == null) {
            w.setUserId(userId);
            weatherDao.insert(w);
        }
        if (dao.start(id, w.getId(), p.json(), m.getSpeed(), m.getAltitude()) == 0) {
            throw new BizException("任务 " + m.getCode() + " 不是待执行状态");
        }
        String from = "DELIVERY".equals(m.getType()) ? "RESERVED" : "IDLE";
        if (droneDao.occupy(d.getId(), from) == 0) {
            throw new BizException(d.getCode() + " 现在是“" + d.getStatusName() + "”状态，不能派发");
        }
        return risk;
    }

    @Override
    public int adhoc(String type, String title, Drone d, Plan p, Integer orderId, int userId) {
        Mission m = new Mission();
        m.setType(type);
        m.setOrderId(orderId);
        m.setTitle(title);
        m.setPath(p.json());
        m.setSpeed(SPEED);
        m.setAltitude((int) ALT);
        m.setDroneId(d.getId());
        m.setUserId(userId);
        m.setPlanTime(new Date());
        m.setCode(nextCode());
        dao.insert(m);
        return m.getId();
    }

    @Override
    public List<Mission> byOrder(int orderId) {
        return dao.byOrder(orderId);
    }

    @Override
    public Replay replay(int id) {
        Mission m = get(id);
        if ("PENDING".equals(m.getStatus())) {
            throw new BizException("任务还没起飞，没有可回放的轨迹");
        }
        List<Telemetry> tel = telemetryDao.byMission(id);
        long t0 = m.getStartTime() != null ? m.getStartTime().getTime()
                : tel.isEmpty() ? 0 : tel.get(0).getTs().getTime();
        Plan plan = plan(m);
        List<double[]> track = new ArrayList<>();
        if (!tel.isEmpty() && tel.get(0).getTs().getTime() > t0) {
            double[] home = plan.pts.get(0);
            track.add(new double[]{r1(home[0]), r1(home[1]), 0, 0, 0, tel.get(0).getBattery()});
        }
        for (Telemetry t : tel) {
            track.add(new double[]{r1(Geo.x(t.getLng())), r1(Geo.y(t.getLat())), (t.getTs().getTime() - t0) / 1000.0,
                    t.getAlt(), t.getSpeed(), t.getBattery()});
        }
        SimpleDateFormat hm = new SimpleDateFormat("HH:mm:ss");
        List<Replay.Mark> marks = new ArrayList<>();
        for (FlightEvent e : eventDao.byMission(id)) {
            marks.add(new Replay.Mark((e.getTs().getTime() - t0) / 1000.0, e.getX(), e.getY(), e.getLevel(), e.getText(),
                    hm.format(e.getTs())));
        }
        for (Alert a : alertDao.find(null, null, null, id)) {
            if (a.getLng() != null) {
                marks.add(new Replay.Mark((a.getCreatedAt().getTime() - t0) / 1000.0, r1(Geo.x(a.getLng())),
                        r1(Geo.y(a.getLat())), a.getLevel(), a.getMessage(), hm.format(a.getCreatedAt())));
            }
        }
        marks.sort(Comparator.comparingDouble(Replay.Mark::t));
        return new Replay(id, m.getCode(), m.getName(), m.getTypeName(), m.getDroneCode(), m.getStatusName(),
                plan.svg(), track, marks);
    }

    @Override
    @Log("气象侦察")
    @Transactional
    public Mission scout(int userId) {
        if (dao.count("SCOUT", "FLYING", false) > 0) {
            throw new BizException("气象侦察正在进行，等这一架落地再派");
        }
        Route r = routeDao.find(null, "气象侦察").stream().findFirst()
                .orElseThrow(() -> new BizException("还没有用途为气象侦察的航线"));
        r = routeDao.get(r.getId());
        List<Drone> list = droneDao.idle("SCOUT", 0);
        list.sort(Comparator.comparing((Drone d) -> d.getModel().getMaxWind()).reversed());
        if (list.isEmpty()) {
            throw new BizException("没有空闲的侦察无人机");
        }
        Drone pick = null;
        StringBuilder why = new StringBuilder();
        for (Drone d : list) {
            Risk risk = assessor.assess(Plan.of(FlightPath.of(r, d)), d, r.getSpeed(), r.getAltitude(), d.getId());
            if (!risk.isRejected()) {
                pick = d;
                break;
            }
            why.append(d.getCode()).append("：").append(String.join("；", risk.getReasons())).append("。");
        }
        if (pick == null) {
            throw new BizException("侦察无人机都不建议起飞。" + why);
        }
        Mission m = new Mission();
        m.setType("SCOUT");
        m.setRouteId(r.getId());
        m.setTitle("气象侦察 " + new SimpleDateFormat("M 月 d 日 HH:mm").format(new Date()));
        m.setDroneId(pick.getId());
        m.setUserId(userId);
        m.setPlanTime(new Date());
        m.setCode(nextCode());
        dao.insert(m);
        launch(m.getId(), userId);
        return get(m.getId());
    }

    @Override
    @Log("中止任务")
    public void abort(int id) {
        Mission m = get(id);
        if (!"FLYING".equals(m.getStatus())) {
            throw new BizException("只有执行中的任务可以中止");
        }
        simulator.recall(id, "人工中止返航");
    }

    @Override
    @Log("注入故障")
    public void fault(int id, String type) {
        simulator.inject(id, type);
    }

    @Override
    @Transactional
    public void finish(int id, String status, int distance, int batteryUsed, int minutes, String reason) {
        Mission m = get(id);
        if (dao.finish(id, status, distance, batteryUsed, reason) == 0) {
            throw new BizException("任务 " + m.getCode() + " 已不在执行中");
        }
        if (droneDao.release(m.getDroneId(), minutes) == 0) {
            throw new BizException(m.getDroneCode() + " 状态异常，无法归还");
        }
        if ("DELIVERY".equals(m.getType())) {
            orders.landed(id, reason);
        } else if ("VERIFY".equals(m.getType())) {
            findings.landed(id);
        }
    }

    @Override
    @Log("删除任务")
    public void delete(int id) {
        Mission m = get(id);
        if ("DELIVERY".equals(m.getType())) {
            throw new BizException(m.getCode() + " 是配送任务，请在服务单里撤回派单");
        }
        if (dao.delete(id) == 0) {
            throw new BizException("只能删除待执行的任务，" + m.getCode() + " 当前" + m.getStatusName());
        }
    }

    private static double r1(double v) {
        return Math.round(v * 10) / 10.0;
    }

    private String nextCode() {
        String prefix = "M" + new SimpleDateFormat("yyyyMMdd").format(new Date());
        return prefix + String.format("%03d", dao.lastSeq(prefix) + 1);
    }
}
