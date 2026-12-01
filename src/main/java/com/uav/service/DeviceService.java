package com.uav.service;

import com.uav.sim.DeviceReply;
import com.uav.sim.DeviceReport;

import java.util.Map;

public interface DeviceService {
    boolean accepts(String key);

    Map<String, Object> mission(String drone);

    DeviceReply report(DeviceReport r);
}
