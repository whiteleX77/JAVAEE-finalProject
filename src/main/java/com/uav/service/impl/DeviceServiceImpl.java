package com.uav.service.impl;

import com.uav.common.BizException;
import com.uav.common.Geo;
import com.uav.common.NotFoundException;
import com.uav.dao.DroneDao;
import com.uav.dao.MissionDao;
import com.uav.dao.RouteDao;
import com.uav.entity.Drone;
import com.uav.entity.Mission;
import com.uav.entity.Route;
import com.uav.service.DeviceService;
import com.uav.sim.DeviceReply;
import com.uav.sim.DeviceReport;
import com.uav.sim.FlightPath;
import com.uav.sim.FlightSimulator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DeviceServiceImpl implements DeviceService {
    @Value("${device.key}")
    private String key;
    @Autowired
    private DroneDao droneDao;
    @Autowired
    private MissionDao missionDao;
    @Autowired
    private RouteDao routeDao;
    @Autowired
    private FlightSimulator simulator;

    @Override
    public boolean accepts(String k) {
        return k != null && MessageDigest.isEqual(key.getBytes(StandardCharsets.UTF_8),
                k.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Map<String, Object> mission(String code) {
        Drone d = device(code);
        Mission m = current(d);
        Route r = routeDao.get(m.getRouteId());
        List<double[]> path = FlightPath.of(r, d).stream()
                .map(p -> new double[]{Math.round(Geo.lng(p[0]) * 1e7) / 1e7, Math.round(Geo.lat(p[1]) * 1e7) / 1e7})
                .toList();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("missionId", m.getId());
        data.put("code", m.getCode());
        data.put("route", r.getName());
        data.put("alt", r.getAltitude());
        data.put("speed", r.getSpeed());
        data.put("path", path);
        return data;
    }

    @Override
    public DeviceReply report(DeviceReport r) {
        if (r.lng() == null || r.lat() == null || r.alt() == null || r.speed() == null || r.battery() == null) {
            throw new BizException("lng、lat、alt、speed、battery 都要上报");
        }
        if (!Geo.onMap(r.lng(), r.lat())) {
            throw new BizException("位置超出校园作业区");
        }
        if (r.battery() < 0 || r.battery() > 100 || r.alt() < 0 || r.speed() < 0) {
            throw new BizException("电量在 0 到 100 之间，高度和速度不能是负数");
        }
        return simulator.report(current(device(r.drone())).getId(), r);
    }

    private Drone device(String code) {
        Drone d = code == null ? null : droneDao.getByCode(code);
        if (d == null) {
            throw new NotFoundException("没有编号为 " + code + " 的无人机");
        }
        if (!d.isDevice()) {
            throw new BizException(d.getCode() + " 由模拟器驱动，不接收设备上报");
        }
        return d;
    }

    private Mission current(Drone d) {
        return missionDao.flying().stream().filter(m -> m.getDroneId().equals(d.getId())).findFirst()
                .orElseThrow(() -> new BizException(d.getCode() + " 当前没有执行中的任务"));
    }
}
