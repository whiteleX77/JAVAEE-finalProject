package com.uav.controller;

import com.uav.common.Result;
import com.uav.service.DeviceService;
import com.uav.sim.DeviceReport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/device")
public class DeviceController {
    @Autowired
    private DeviceService service;

    @GetMapping("/mission")
    public Result mission(@RequestParam("drone") String drone) {
        return Result.ok(service.mission(drone));
    }

    @PostMapping("/telemetry")
    public Result telemetry(@RequestBody DeviceReport report) {
        return Result.ok(service.report(report));
    }
}
