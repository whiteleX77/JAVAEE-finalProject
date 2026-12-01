package com.uav.service;

import com.github.pagehelper.PageInfo;
import com.uav.entity.Alert;

import java.util.List;

public interface AlertService {
    PageInfo<Alert> page(String type, String level, String status, int page);

    List<Alert> byMission(int missionId);

    List<Alert> open(int limit);

    int countOpen();

    void close(int id, int userId, String note);
}
