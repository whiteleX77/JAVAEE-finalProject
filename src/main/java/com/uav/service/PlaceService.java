package com.uav.service;

import com.uav.entity.Place;

import java.util.List;

public interface PlaceService {
    List<String> TYPES = List.of("宿舍", "教学楼", "办公楼", "图书馆", "体育馆", "食堂", "校医室", "快递站", "其他");

    static List<String> targetTypes(String role) {
        return "TEACHER".equals(role) ? List.of("教学楼", "办公楼", "图书馆", "其他")
                : List.of("宿舍", "图书馆", "体育馆");
    }

    List<Place> list(String kw, String type);

    List<Place> targets(String role);

    Place get(int id);

    void save(Place p);

    void delete(int id);
}
