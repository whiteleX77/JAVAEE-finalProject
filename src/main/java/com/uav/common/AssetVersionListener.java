package com.uav.common;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

public class AssetVersionListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        sce.getServletContext().setAttribute("ver", Long.toString(System.currentTimeMillis(), 36));
    }
}
