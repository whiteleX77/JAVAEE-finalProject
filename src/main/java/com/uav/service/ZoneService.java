package com.uav.service;

import com.uav.entity.NoFlyZone;

import java.util.List;

public interface ZoneService {
    List<NoFlyZone> enabled();
}
