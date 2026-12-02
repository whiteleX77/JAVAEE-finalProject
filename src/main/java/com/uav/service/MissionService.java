package com.uav.service;

import com.github.pagehelper.PageInfo;
import com.uav.entity.Drone;
import com.uav.entity.Mission;
import com.uav.entity.Telemetry;
import com.uav.sim.FlightView;
import com.uav.sim.Plan;
import com.uav.sim.Replay;
import com.uav.sim.Risk;

import java.util.List;

public interface MissionService {
    double SPEED = 10;
    double ALT = 60;

    PageInfo<Mission> page(String kw, String status, Integer droneId, String type, int page);

    Mission get(int id);

    Plan plan(Mission m);

    List<Drone> drones();

    List<Telemetry> track(int id);

    List<FlightView> flights();

    List<Mission> flown();

    Risk assess(int routeId, int droneId);

    Risk assess(Mission m);

    void create(Mission m, int userId);

    void start(int id, int userId);

    Risk launch(int id, int userId);

    int adhoc(String type, String title, Drone d, Plan p, Integer orderId, int userId);

    List<Mission> byOrder(int orderId);

    Replay replay(int id);

    Mission scout(int userId);

    void abort(int id);

    void fault(int id, String type);

    void finish(int id, String status, int distance, int batteryUsed, int minutes, String reason);

    void delete(int id);
}
