package com.uav.service;

import com.uav.entity.Forecast;

import java.util.Date;
import java.util.List;

public interface ForecastService {
    int fetch();

    List<Forecast> upcoming(int hours);

    Date lastFetch();
}
