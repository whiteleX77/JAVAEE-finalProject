package com.uav.controller;

import com.uav.service.MissionService;
import com.uav.service.ZoneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MonitorController {
    @Autowired
    private MissionService missions;
    @Autowired
    private ZoneService zones;

    @GetMapping("/monitor")
    public String monitor(Model model) {
        model.addAttribute("zones", zones.enabled());
        model.addAttribute("drones", missions.drones());
        model.addAttribute("pending", missions.page(null, "PENDING", null, null, 1).getList());
        return "monitor";
    }
}
