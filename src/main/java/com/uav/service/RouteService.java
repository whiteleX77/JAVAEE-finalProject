package com.uav.service;

import com.uav.entity.NoFlyZone;
import com.uav.entity.Route;
import com.uav.entity.Waypoint;

import java.util.List;

public interface RouteService {
    List<Route> find(String kw, String purpose);

    List<Route> all();

    Route get(int id);

    void save(Route r, String points, int userId);

    void delete(int id);

    List<String> crossings(List<Waypoint> points, List<NoFlyZone> zones);
}
