package com.uav.controller;

import com.uav.common.Result;
import com.uav.entity.Notice;
import com.uav.entity.User;
import com.uav.service.NoticeService;
import com.uav.service.TodoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttribute;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/notices")
public class NoticeController {
    @Autowired
    private NoticeService service;
    @Autowired
    private TodoService todos;

    @GetMapping
    public String list(@SessionAttribute("user") User user, Model model) {
        model.addAttribute("list", service.mine(user.getId()));
        return "notices";
    }

    @GetMapping("/poll")
    @ResponseBody
    public Result poll(@RequestParam(value = "after", required = false) Integer after,
                       @SessionAttribute("user") User user) {
        int id = user.getId();
        List<Notice> fresh = after == null ? List.of() : service.fresh(id, after);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("last", !fresh.isEmpty() ? fresh.get(0).getId() : after != null ? after : service.lastId(id));
        data.put("unread", service.unread(id));
        data.put("fresh", fresh);
        if (user.isStaff()) {
            data.put("orders", todos.countOrders(user));
            data.put("reports", todos.countReports(user));
        }
        return Result.ok(data);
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
