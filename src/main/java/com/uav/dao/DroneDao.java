package com.uav.dao;

import com.uav.entity.Drone;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DroneDao {
    List<Drone> find(@Param("kw") String kw, @Param("modelId") Integer modelId, @Param("status") String status);

    Drone get(int id);

    Drone getByCode(String code);

    int maintain(@Param("id") int id, @Param("status") String status, @Param("reset") boolean reset);

    int insert(Drone d);

    int update(Drone d);

    int delete(int id);

    int countByCode(@Param("code") String code, @Param("id") Integer id);

    int countBySn(@Param("sn") String sn, @Param("id") Integer id);

    List<Drone> usable();

    int occupy(int id);

    int release(@Param("id") int id, @Param("minutes") int minutes);
}
