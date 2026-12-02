package com.uav.controller;

import com.uav.common.Result;
import com.uav.service.AlertService;
import com.uav.service.MissionService;
import com.uav.service.RouteService;
import com.uav.service.WeatherService;
import com.uav.sim.FlightSimulator;
import com.uav.sim.FlightView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {
    @Autowired
    private FlightSimulator simulator;
    @Autowired
    private WeatherService weather;
    @Autowired
    private AlertService alerts;
    @Autowired
    private RouteService routes;
    @Autowired
    private MissionService missions;

    @GetMapping("/monitor")
    public Result monitor() {
        simulator.sync();
        List<FlightView> flights = simulator.snapshot();
        Map<Integer, String> shapes = new HashMap<>();
        for (FlightView f : flights) {
            shapes.computeIfAbsent(f.routeId(), id -> routes.get(id).getSvgPoints());
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("time", new Date());
        data.put("weather", weather.current());
        data.put("flights", flights);
        data.put("routes", shapes);
        data.put("alerts", alerts.open(8));
        data.put("openAlerts", alerts.countOpen());
        return Result.ok(data);
    }

    @GetMapping("/risk")
    public Result risk(@RequestParam("routeId") int routeId, @RequestParam("droneId") int droneId) {
        return Result.ok(missions.assess(routeId, droneId, weather.current()));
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
