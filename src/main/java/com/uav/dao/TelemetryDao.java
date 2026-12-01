package com.uav.dao;

import com.uav.entity.Telemetry;

import java.util.List;

public interface TelemetryDao {
    int insert(Telemetry t);

    List<Telemetry> byMission(int missionId);
}
