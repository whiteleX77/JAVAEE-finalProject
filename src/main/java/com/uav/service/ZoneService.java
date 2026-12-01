package com.uav.service;

import com.uav.entity.NoFlyZone;

import java.util.List;

public interface ZoneService {
    List<NoFlyZone> enabled();

    List<NoFlyZone> find(String kw, Boolean enabled);

    NoFlyZone get(int id);

    void save(NoFlyZone z);

    void delete(int id);

    void toggle(int id);
}
