package com.uav.dao;

import com.uav.entity.Alert;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AlertDao {
    List<Alert> find(@Param("type") String type, @Param("level") String level, @Param("status") String status,
                     @Param("missionId") Integer missionId);

    List<Alert> open(int limit);

    int countOpen();

    int insert(Alert a);

    int close(@Param("id") int id, @Param("handlerId") int handlerId, @Param("note") String note);
}
