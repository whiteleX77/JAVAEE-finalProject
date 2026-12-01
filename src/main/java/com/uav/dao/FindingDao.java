package com.uav.dao;

import com.uav.entity.Finding;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface FindingDao {
    List<Finding> find(@Param("category") String category, @Param("status") String status,
                       @Param("dept") String dept, @Param("missionId") Integer missionId);

    Finding get(int id);

    int insert(Finding f);

    int update(Finding f);

    int delete(int id);

    int move(@Param("id") int id, @Param("from") String from, @Param("to") String to, @Param("note") String note);
}
