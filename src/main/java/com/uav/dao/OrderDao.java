package com.uav.dao;

import com.uav.entity.ServiceOrder;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OrderDao {
    List<ServiceOrder> find(@Param("status") String status, @Param("category") String category,
                            @Param("dept") String dept, @Param("kw") String kw);

    List<ServiceOrder> mine(int userId);

    ServiceOrder get(int id);

    ServiceOrder byMission(int missionId);

    List<ServiceOrder> byFinding(int findingId);

    List<ServiceOrder> preemptable();

    int ahead(int id);

    List<Integer> waiting();

    int countTodo(@Param("dept") String dept);

    int lastSeq(String prefix);

    int insert(ServiceOrder o);

    int accept(@Param("id") int id, @Param("staffId") int staffId);

    int reject(@Param("id") int id, @Param("staffId") int staffId, @Param("note") String note);

    int assign(@Param("id") int id, @Param("missionId") int missionId, @Param("code") String code);

    int takeoff(int id);

    int delivered(int id);

    int requeue(@Param("id") int id, @Param("hold") boolean hold, @Param("note") String note);

    int unassign(int id);

    int note(@Param("id") int id, @Param("note") String note);

    int receive(@Param("id") int id, @Param("userId") int userId);

    int cancel(@Param("id") int id, @Param("note") String note);
}
