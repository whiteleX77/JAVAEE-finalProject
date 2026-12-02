package com.uav.service;

import com.github.pagehelper.PageInfo;
import com.uav.entity.Finding;
import com.uav.entity.Mission;
import com.uav.entity.ServiceOrder;
import com.uav.entity.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface FindingService {
    List<String> CATEGORIES = List.of("积水", "漂浮物", "屋顶破损", "围墙破损", "设施损坏", "消防隐患", "人员聚集",
            "人员受伤", "其他");
    List<String> DEPTS = List.of("后勤处", "保卫处", "宿管中心", "校医室", "教务处", "其他");
    List<String> PUBLIC_CATEGORIES = List.of("人员受伤", "消防隐患", "设施损坏", "积水", "人员聚集", "其他");
    Map<String, String> ROUTING = Map.of("人员受伤", "校医室", "消防隐患", "保卫处", "设施损坏", "后勤处", "积水", "后勤处",
            "人员聚集", "保卫处", "其他", "保卫处");

    PageInfo<Finding> page(String category, String status, String dept, String source, int page);

    List<Finding> all(String category, String status, String dept);

    List<Finding> byMission(int missionId);

    List<Finding> mine(int userId);

    Finding mine(int id, int userId);

    Finding get(int id);

    int countOpen();

    void report(Finding f, MultipartFile photo, int userId);

    void submit(Finding f, MultipartFile photo, User u);

    void update(Finding f, MultipartFile photo);

    void delete(int id);

    void move(int id, String action, String note, User staff);

    Mission verify(int id, User staff);

    void judge(int id, boolean real, String note, User staff);

    ServiceOrder aid(int id, String category, User staff);

    void arrived(int missionId);

    void landed(int missionId);
}
