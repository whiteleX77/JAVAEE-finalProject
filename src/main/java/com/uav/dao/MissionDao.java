package com.uav.dao;

import com.uav.entity.Mission;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MissionDao {
    List<Mission> find(@Param("kw") String kw, @Param("status") String status, @Param("droneId") Integer droneId,
                       @Param("type") String type);

    Mission get(int id);

    List<Mission> flying();

    List<Mission> flown();

    List<Mission> byOrder(int orderId);

    int count(@Param("type") String type, @Param("status") String status, @Param("today") boolean today);

    int insert(Mission m);

    int start(@Param("id") int id, @Param("weatherId") int weatherId, @Param("path") String path,
              @Param("speed") double speed, @Param("altitude") int altitude);

    int finish(@Param("id") int id, @Param("status") String status, @Param("distance") int distance,
               @Param("batteryUsed") int batteryUsed, @Param("remark") String remark);

    int delete(int id);

    int lastSeq(String prefix);
}
