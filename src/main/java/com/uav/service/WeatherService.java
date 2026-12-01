package com.uav.service;

import com.github.pagehelper.PageInfo;
import com.uav.entity.Weather;

public interface WeatherService {
    Weather current();

    Weather get(int id);

    PageInfo<Weather> page(String turbulence, int page);

    void record(Weather w, int userId);
}
