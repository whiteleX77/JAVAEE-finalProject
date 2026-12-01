package com.uav.dao;

import com.uav.entity.Route;
import com.uav.entity.Waypoint;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface RouteDao {
    List<Route> find(@Param("kw") String kw, @Param("purpose") String purpose);

    List<Route> all();

    Route get(int id);

    int insert(Route r);

    int update(Route r);

    int delete(int id);

    int countByName(@Param("name") String name, @Param("id") Integer id);

    int deleteWaypoints(int routeId);

    int insertWaypoints(@Param("routeId") int routeId, @Param("list") List<Waypoint> list);
}
