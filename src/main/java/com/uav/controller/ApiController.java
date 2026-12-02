package com.uav.controller;

import com.uav.common.Result;
import com.uav.service.AlertService;
import com.uav.service.FindingService;
import com.uav.service.MissionService;
import com.uav.service.OrderService;
import com.uav.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {
    @Autowired
    private WeatherService weather;
    @Autowired
    private AlertService alerts;
    @Autowired
    private MissionService missions;
    @Autowired
    private OrderService orders;
    @Autowired
    private FindingService findings;

    @GetMapping("/monitor")
    public Result monitor() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("time", new Date());
        data.put("weather", weather.current());
        data.put("flights", missions.flights());
        data.put("alerts", alerts.open(8));
        data.put("openAlerts", alerts.countOpen());
        data.put("queued", orders.count("SUBMITTED") + orders.count("QUEUED"));
        data.put("reports", findings.countOpen());
        return Result.ok(data);
    }

    @GetMapping("/risk")
    public Result risk(@RequestParam("routeId") int routeId, @RequestParam("droneId") int droneId) {
        return Result.ok(missions.assess(routeId, droneId));
    }

    @GetMapping("/missions/{id}/replay")
    public Result replay(@PathVariable("id") int id) {
        return Result.ok(missions.replay(id));
    }

    @PostMapping("/missions/{id}/fault")
    public Result fault(@PathVariable("id") int id, @RequestParam("type") String type) {
        missions.fault(id, type);
        return Result.ok(null);
    }

    @PostMapping("/missions/{id}/abort")
    public Result abort(@PathVariable("id") int id) {
        missions.abort(id);
        return Result.ok(null);
    }
}
