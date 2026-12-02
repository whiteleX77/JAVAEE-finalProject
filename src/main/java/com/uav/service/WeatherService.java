package com.uav.service;

import com.github.pagehelper.PageInfo;
import com.uav.entity.Weather;

import java.util.List;
import java.util.Map;

public interface WeatherService {
    record Wind(Weather weather, String note, String caution) {
    }

    Weather current();

    Weather get(int id);

    Map<String, Weather> zones();

    Weather lastScout();

    boolean scoutedToday();

    PageInfo<Weather> page(String turbulence, String source, int page);

    List<Weather> byMission(int missionId);

    void record(Weather w, int userId);

    Wind forPath(List<double[]> path);

    void scouted(int missionId, double[][] winds);
}
