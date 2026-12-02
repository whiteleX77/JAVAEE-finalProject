package com.uav.controller;

import com.uav.entity.User;
import com.uav.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

@Controller
@RequestMapping("/notices")
public class NoticeController {
    @Autowired
    private NoticeService service;

    @GetMapping
    public String list(@SessionAttribute("user") User user, Model model) {
        model.addAttribute("list", service.mine(user.getId()));
        return "notices";
    }

    @PostMapping("/read")
    public String read(@RequestParam(value = "id", required = false) Integer id,
                       @RequestParam(value = "to", required = false) String to, @SessionAttribute("user") User user) {
        if (id == null) {
            service.readAll(user.getId());
            return "redirect:/notices";
        }
        service.read(id, user.getId());
        return "redirect:" + (to != null && to.startsWith("/") && !to.startsWith("//") ? to : "/notices");
    }
}
