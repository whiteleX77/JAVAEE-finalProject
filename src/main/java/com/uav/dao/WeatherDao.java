package com.uav.dao;

import com.uav.entity.Weather;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface WeatherDao {
    Weather latest();

    Weather get(int id);

    List<Weather> find(@Param("turbulence") String turbulence);

    int insert(Weather w);
}
