package com.uav.dao;

import com.uav.entity.Forecast;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface ForecastDao {
    List<Forecast> between(@Param("from") Date from, @Param("to") Date to);

    Forecast at(Date t);

    Date lastFetch();

    int save(Forecast f);
}
