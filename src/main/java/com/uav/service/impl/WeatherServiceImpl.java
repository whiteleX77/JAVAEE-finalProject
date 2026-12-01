package com.uav.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.dao.WeatherDao;
import com.uav.entity.Weather;
import com.uav.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class WeatherServiceImpl implements WeatherService {
    private static final Set<String> LEVELS = Set.of("LIGHT", "MODERATE", "SEVERE");

    @Autowired
    private WeatherDao dao;

    @Override
    public Weather current() {
        return dao.latest();
    }

    @Override
    public Weather get(int id) {
        return dao.get(id);
    }

    @Override
    public PageInfo<Weather> page(String turbulence, int page) {
        PageHelper.startPage(page, 10);
        return new PageInfo<>(dao.find(turbulence));
    }

    @Override
    @Log("录入风况")
    public void record(Weather w, int userId) {
        if (w.getWindSpeed() == null || w.getWindSpeed() < 0 || w.getWindSpeed() > 30) {
            throw new BizException("风速要在 0 到 30 米每秒之间");
        }
        if (w.getWindDir() == null || w.getWindDir() < 0 || w.getWindDir() > 359) {
            throw new BizException("风向要在 0 到 359 度之间");
        }
        if (!LEVELS.contains(w.getTurbulence())) {
            throw new BizException("请选择湍流等级");
        }
        w.setUserId(userId);
        dao.insert(w);
    }
}
