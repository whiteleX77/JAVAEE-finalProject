package com.uav.service;

import com.uav.entity.Route;

import java.util.List;

public interface RouteService {
    List<String> PURPOSES = List.of("安防巡逻", "设施巡检", "水域巡查", "活动保障", "气象侦察");

    List<Route> find(String kw, String purpose);

    List<Route> all();

    Route get(int id);

    void save(Route r, String points, int userId);

    void delete(int id);
}
