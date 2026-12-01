package com.uav.dao;

import com.uav.entity.Maintenance;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MaintenanceDao {
    List<Maintenance> find(@Param("droneId") Integer droneId, @Param("type") String type);

    Maintenance get(int id);

    int insert(Maintenance m);

    int update(Maintenance m);

    int delete(int id);
}
