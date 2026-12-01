package com.uav.controller;

import com.uav.interceptor.Admin;
import com.uav.service.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@Admin
@RequestMapping("/logs")
public class LogController {
    @Autowired
    private LogService service;

    @GetMapping
    public String list(@RequestParam(value = "username", required = false) String username,
                       @RequestParam(value = "action", required = false) String action,
                       @RequestParam(value = "ok", required = false) Boolean ok,
                       @RequestParam(value = "from", required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                       @RequestParam(value = "to", required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                       @RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        model.addAttribute("page", service.page(username, action, ok, from, to, page));
        model.addAttribute("username", username);
        model.addAttribute("action", action);
        model.addAttribute("ok", ok);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "log/list";
    }
}
