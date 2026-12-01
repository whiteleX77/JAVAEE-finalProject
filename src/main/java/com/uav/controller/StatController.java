package com.uav.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uav.service.StatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;
import java.util.Set;

@Controller
public class StatController {
    private static final Set<Integer> RANGES = Set.of(7, 30, 90);
    private final ObjectMapper json = new ObjectMapper();

    @Autowired
    private StatService service;

    @GetMapping("/stats")
    public String stats(@RequestParam(value = "days", defaultValue = "30") int days, Model model)
            throws JsonProcessingException {
        int range = RANGES.contains(days) ? days : 30;
        Map<String, Object> s = service.summary(range);
        model.addAttribute("s", s);
        model.addAttribute("days", range);
        model.addAttribute("json", json.writeValueAsString(s).replace("<", "\\u003c"));
        return "stats";
    }
}
