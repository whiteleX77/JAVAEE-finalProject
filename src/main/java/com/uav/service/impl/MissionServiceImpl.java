package com.uav.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.common.NotFoundException;
import com.uav.dao.DroneDao;
import com.uav.dao.MissionDao;
import com.uav.dao.RouteDao;
import com.uav.dao.TelemetryDao;
import com.uav.dao.WeatherDao;
import com.uav.dao.ZoneDao;
import com.uav.entity.Drone;
import com.uav.entity.Mission;
import com.uav.entity.Route;
import com.uav.entity.Telemetry;
import com.uav.entity.Weather;
import com.uav.service.MissionService;
import com.uav.sim.FlightPath;
import com.uav.sim.FlightSimulator;
import com.uav.sim.Risk;
import com.uav.sim.RiskEvaluator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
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
    private ZoneDao zoneDao;
    @Autowired
    private TelemetryDao telemetryDao;
    @Autowired
    private RiskEvaluator evaluator;
    @Autowired
    private FlightSimulator simulator;

    @Override
    public PageInfo<Mission> page(String kw, String status, Integer droneId, int page) {
        PageHelper.startPage(page, 10);
        return new PageInfo<>(dao.find(kw, status, droneId));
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
    public List<Drone> drones() {
        return droneDao.usable();
    }

    @Override
    public List<Telemetry> track(int id) {
        return telemetryDao.byMission(id);
    }

    @Override
    public List<Mission> flown() {
        return dao.flown();
    }

    @Override
    public Risk assess(int routeId, int droneId, Weather w) {
        Route r = routeDao.get(routeId);
        Drone d = droneDao.get(droneId);
        if (r == null || d == null) {
            throw new BizException("航线或无人机不存在");
        }
        if (w == null) {
            throw new BizException("还没有风况记录，请先到风况页录入当前风况");
        }
        long seed = routeId * 100003L + droneId * 1009L + w.getId();
        return evaluator.evaluate(FlightPath.of(r, d), r.getSpeed(), r.getAltitude(), w, d.getModel(),
                zoneDao.enabled(), seed);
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
        String prefix = "M" + new SimpleDateFormat("yyyyMMdd").format(new Date());
        m.setCode(prefix + String.format("%03d", dao.countByPrefix(prefix) + 1));
        m.setUserId(userId);
        dao.insert(m);
    }

    @Override
    @Log("派发任务")
    @Transactional
    public void start(int id) {
        Mission m = get(id);
        Weather w = weatherDao.latest();
        if (w == null) {
            throw new BizException("还没有风况记录，请先到风况页录入当前风况");
        }
        if (dao.start(id, w.getId()) == 0) {
            throw new BizException("任务 " + m.getCode() + " 不是待执行状态");
        }
        Risk r = assess(m.getRouteId(), m.getDroneId(), w);
        if (r.isRejected()) {
            throw new BizException("风扰评估结论为不建议起飞：" + String.join("；", r.getReasons()));
        }
        if (droneDao.occupy(m.getDroneId()) == 0) {
            throw new BizException(m.getDroneCode() + " 当前不是空闲状态，不能派发");
        }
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
    }

    @Override
    @Log("删除任务")
    public void delete(int id) {
        Mission m = get(id);
        if (dao.delete(id) == 0) {
            throw new BizException("只能删除待执行的任务，" + m.getCode() + " 当前" + m.getStatusName());
        }
    }
}
