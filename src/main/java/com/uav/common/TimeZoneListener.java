package com.uav.common;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

import java.util.TimeZone;

public class TimeZoneListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"));
    }
}
