package com.uav.dao;

import com.uav.entity.FlightEvent;

import java.util.List;

public interface EventDao {
    int insert(FlightEvent e);

    List<FlightEvent> byMission(int missionId);
}
