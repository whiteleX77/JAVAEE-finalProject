package com.uav.dao;

import com.uav.entity.Finding;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface FindingDao {
    List<Finding> find(@Param("category") String category, @Param("status") String status,
                       @Param("dept") String dept, @Param("missionId") Integer missionId,
                       @Param("source") String source, @Param("reporterId") Integer reporterId);

    Finding get(int id);

    Finding byVerify(int missionId);

    int countOpen(@Param("dept") String dept);

    int insert(Finding f);

    int update(Finding f);

    int delete(int id);

    int move(@Param("id") int id, @Param("from") String from, @Param("to") String to, @Param("note") String note);

    int verifying(@Param("id") int id, @Param("missionId") int missionId);

    int arrived(int missionId);

    int unverify(@Param("missionId") int missionId, @Param("note") String note);

    int judge(@Param("id") int id, @Param("real") boolean real, @Param("urgent") boolean urgent,
              @Param("note") String note);
}
