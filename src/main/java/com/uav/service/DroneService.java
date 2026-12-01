package com.uav.service;

import com.github.pagehelper.PageInfo;
import com.uav.entity.Drone;
import com.uav.entity.DroneModel;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DroneService {
    PageInfo<Drone> page(String kw, Integer modelId, String status, int page);

    Drone get(int id);

    List<Drone> all();

    List<DroneModel> models();

    void save(Drone d, MultipartFile photo);

    void delete(int id);
}
