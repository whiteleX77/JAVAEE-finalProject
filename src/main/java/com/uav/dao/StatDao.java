package com.uav.dao;

import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatDao {
    Map<String, Object> kpi(@Param("since") LocalDate since);

    List<Map<String, Object>> daily(@Param("since") LocalDate since);

    List<Map<String, Object>> droneMinutes(@Param("since") LocalDate since);

    List<Map<String, Object>> routeFlights(@Param("since") LocalDate since);

    List<Map<String, Object>> alertTypes(@Param("since") LocalDate since);

    List<Map<String, Object>> turbulence(@Param("since") LocalDate since);

    List<Map<String, Object>> findingCategories(@Param("since") LocalDate since);

    List<Map<String, Object>> deptHours(@Param("since") LocalDate since);

    List<Map<String, Object>> orders(@Param("since") LocalDate since);
}
