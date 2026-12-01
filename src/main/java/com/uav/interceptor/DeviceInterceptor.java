package com.uav.interceptor;

import com.uav.service.DeviceService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.servlet.HandlerInterceptor;

public class DeviceInterceptor implements HandlerInterceptor {
    @Autowired
    private DeviceService devices;

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) throws Exception {
        if (devices.accepts(req.getHeader("X-Device-Key"))) {
            return true;
        }
        resp.setStatus(401);
        resp.setContentType("application/json;charset=UTF-8");
        resp.getWriter().write("{\"code\":401,\"msg\":\"设备密钥不对\"}");
        return false;
    }
}
