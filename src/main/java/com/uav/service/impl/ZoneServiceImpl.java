package com.uav.service.impl;

import com.uav.dao.ZoneDao;
import com.uav.entity.NoFlyZone;
import com.uav.service.ZoneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ZoneServiceImpl implements ZoneService {
    @Autowired
    private ZoneDao dao;

    @Override
    public List<NoFlyZone> enabled() {
        return dao.enabled();
    }
}
