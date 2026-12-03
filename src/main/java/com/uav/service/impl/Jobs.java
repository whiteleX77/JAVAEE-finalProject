package com.uav.service.impl;

import com.uav.dao.MissionDao;
import com.uav.dao.UserDao;
import com.uav.entity.User;
import com.uav.service.ForecastService;
import com.uav.service.MissionService;
import com.uav.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Component
public class Jobs {
    private static final Logger log = Logger.getLogger(Jobs.class.getName());

    @Autowired
    private MissionService missions;
    @Autowired
    private ForecastService forecasts;
    @Autowired
    private OrderService orders;
    @Autowired
    private MissionDao missionDao;
    @Autowired
    private UserDao userDao;

    public void scout() {
        List<User> admins = userDao.find(null, "ADMIN", true);
        if (!admins.isEmpty() && missionDao.count("SCOUT", null, true) == 0) {
            run("早上的气象侦察没有派出", () -> missions.scout(admins.get(0).getId()));
        }
    }

    public void dispatch() {
        for (int id : orders.waiting()) {
            run("服务单 " + id + " 自动派机失败", () -> orders.dispatch(id));
        }
    }

    public void forecast() {
        run("定时获取天气预报失败", forecasts::fetch);
    }

    private void run(String what, Runnable job) {
        try {
            job.run();
        } catch (Exception e) {
            log.log(Level.WARNING, what + "：" + e.getMessage());
        }
    }
}
