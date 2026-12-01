package com.uav.service;

import com.github.pagehelper.PageInfo;
import com.uav.entity.Maintenance;

import java.util.List;

public interface MaintenanceService {
    List<String> TYPES = List.of("保养", "维修", "换电池", "固件升级");

    PageInfo<Maintenance> page(Integer droneId, String type, int page);

    Maintenance get(int id);

    void add(Maintenance m, String after, int userId);

    void update(Maintenance m);

    void delete(int id);
}
