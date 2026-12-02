package com.uav.dao;

import com.uav.entity.Weather;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface WeatherDao {
    Weather latest();

    Weather latestIn(String zone);

    Weather last(String source);

    List<Weather> byMission(int missionId);

    Weather get(int id);

    List<Weather> find(@Param("turbulence") String turbulence, @Param("source") String source);

    int insert(Weather w);
}
