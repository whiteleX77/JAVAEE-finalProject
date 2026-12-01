package com.uav.service;

import com.github.pagehelper.PageInfo;
import com.uav.entity.Finding;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FindingService {
    List<String> CATEGORIES = List.of("积水", "漂浮物", "屋顶破损", "围墙破损", "人员聚集", "其他");
    List<String> DEPTS = List.of("后勤处", "保卫处", "宿管中心", "其他");

    PageInfo<Finding> page(String category, String status, String dept, int page);

    List<Finding> all(String category, String status, String dept);

    List<Finding> byMission(int missionId);

    Finding get(int id);

    void report(Finding f, MultipartFile photo, int userId);

    void update(Finding f, MultipartFile photo);

    void delete(int id);

    void move(int id, String action, String note);
}
