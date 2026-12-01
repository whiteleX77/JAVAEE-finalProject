package com.uav.dao;

import com.uav.entity.NoFlyZone;

import java.util.List;

public interface ZoneDao {
    List<NoFlyZone> enabled();
}
