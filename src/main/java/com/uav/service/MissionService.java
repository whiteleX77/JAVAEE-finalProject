package com.uav.service;

import com.github.pagehelper.PageInfo;
import com.uav.entity.Drone;
import com.uav.entity.Mission;
import com.uav.entity.Telemetry;
import com.uav.entity.Weather;
import com.uav.sim.Risk;

import java.util.List;

public interface MissionService {
    PageInfo<Mission> page(String kw, String status, Integer droneId, int page);

    Mission get(int id);

    List<Drone> drones();

    List<Telemetry> track(int id);

    List<Mission> flown();

    Risk assess(int routeId, int droneId, Weather w);

    void create(Mission m, int userId);

    void start(int id);

    void abort(int id);

    void fault(int id, String type);

    void finish(int id, String status, int distance, int batteryUsed, int minutes, String reason);

    void delete(int id);
}
