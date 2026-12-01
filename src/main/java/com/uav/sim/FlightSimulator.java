package com.uav.sim;

import com.uav.common.BizException;
import com.uav.common.Geo;
import com.uav.dao.AlertDao;
import com.uav.dao.DroneDao;
import com.uav.dao.MissionDao;
import com.uav.dao.RouteDao;
import com.uav.dao.TelemetryDao;
import com.uav.dao.WeatherDao;
import com.uav.dao.ZoneDao;
import com.uav.entity.Alert;
import com.uav.entity.Drone;
import com.uav.entity.Mission;
import com.uav.entity.NoFlyZone;
import com.uav.entity.Route;
import com.uav.entity.Telemetry;
import com.uav.entity.Weather;
import com.uav.service.MissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Component("flightSimulator")
public class FlightSimulator {
    private static final Logger log = Logger.getLogger(FlightSimulator.class.getName());

    private final Map<Integer, Flight> flights = new ConcurrentHashMap<>();
    private volatile List<NoFlyZone> zones = List.of();
    private int ticks;

    @Autowired
    private MissionDao missionDao;
    @Autowired
    private RouteDao routeDao;
    @Autowired
    private DroneDao droneDao;
    @Autowired
    private WeatherDao weatherDao;
    @Autowired
    private ZoneDao zoneDao;
    @Autowired
    private TelemetryDao telemetryDao;
    @Autowired
    private AlertDao alertDao;
    @Autowired
    @Lazy
    private MissionService missions;
    @Value("${sim.speed}")
    private int speed;

    public void tick() {
        try {
            if (ticks++ % 5 == 0) {
                zones = zoneDao.enabled();
            }
            sync();
            for (Flight f : flights.values()) {
                advance(f);
            }
        } catch (Exception e) {
            log.log(Level.WARNING, "飞行模拟出错", e);
        }
    }

    public synchronized void sync() {
        List<Mission> list = missionDao.flying();
        Set<Integer> ids = list.stream().map(Mission::getId).collect(Collectors.toSet());
        flights.keySet().retainAll(ids);
        for (Mission m : list) {
            flights.computeIfAbsent(m.getId(), id -> launch(m));
        }
    }

    public List<FlightView> snapshot() {
        List<FlightView> list = new ArrayList<>();
        for (Flight f : flights.values()) {
            synchronized (f) {
                list.add(f.view());
            }
        }
        list.sort(Comparator.comparing(FlightView::code));
        return list;
    }

    public void recall(int missionId, String why) {
        Flight f = find(missionId);
        synchronized (f) {
            f.recall(why);
        }
    }

    public void inject(int missionId, String type) {
        Flight f = find(missionId);
        synchronized (f) {
            switch (type) {
                case "battery" -> f.battery = Math.max(5, f.battery - 35);
                case "gust" -> f.push(6 * Math.signum(f.rnd.nextGaussian()), 15);
                case "drift" -> drift(f);
                default -> throw new BizException("未知的故障类型：" + type);
            }
        }
    }

    private void drift(Flight f) {
        NoFlyZone near = null;
        double best = Double.MAX_VALUE;
        for (NoFlyZone z : zones) {
            double d = Math.hypot(f.x - Geo.x(z.getCenterLng()), f.y - Geo.y(z.getCenterLat())) - z.getRadius();
            if (d < best) {
                best = d;
                near = z;
            }
        }
        if (near == null) {
            f.push(3, 40);
            return;
        }
        double side = f.side(Geo.x(near.getCenterLng()), Geo.y(near.getCenterLat()));
        f.push(Math.signum(side) * RiskEvaluator.GAIN * (Math.max(best, 0) + 15), 40);
    }

    private Flight find(int missionId) {
        Flight f = flights.get(missionId);
        if (f == null) {
            sync();
            f = flights.get(missionId);
        }
        if (f == null) {
            throw new BizException("这个任务不在飞行中");
        }
        return f;
    }

    private Flight launch(Mission m) {
        Route r = routeDao.get(m.getRouteId());
        Drone d = droneDao.get(m.getDroneId());
        Weather w = m.getWeatherId() == null ? weatherDao.latest() : weatherDao.get(m.getWeatherId());
        return new Flight(m, r, d, w, FlightPath.of(r, d));
    }

    private void advance(Flight f) {
        List<Alert> raised;
        Telemetry t = new Telemetry();
        synchronized (f) {
            for (int i = 0; i < speed && !f.done; i++) {
                f.step(zones);
            }
            raised = new ArrayList<>(f.events);
            f.events.clear();
            t.setMissionId(f.missionId);
            t.setTs(new Date());
            t.setLng(Geo.lng(f.x));
            t.setLat(Geo.lat(f.y));
            t.setAlt(f.alt + Math.round(f.rnd.nextGaussian() * 3) / 10.0);
            t.setSpeed(Math.round(f.speed * 10) / 10.0);
            t.setBattery((int) Math.max(0, Math.round(f.battery)));
            t.setDeviation(Math.round(Math.abs(f.e) * 10) / 10.0);
        }
        telemetryDao.insert(t);
        raised.forEach(alertDao::insert);
        if (f.done) {
            flights.remove(f.missionId);
            missions.finish(f.missionId, f.returning ? "ABORTED" : "DONE", (int) Math.round(f.distance),
                    (int) Math.round(100 - Math.max(0, f.battery)), (int) Math.ceil(f.seconds / 60.0), f.reason);
        }
    }
}
