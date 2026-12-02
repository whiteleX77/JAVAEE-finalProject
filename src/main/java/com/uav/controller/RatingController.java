package com.uav.controller;

import com.uav.interceptor.Admin;
import com.uav.service.RatingService;
import com.uav.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Admin
@Controller
@RequestMapping("/ratings")
public class RatingController {
    @Autowired
    private RatingService service;

    @GetMapping
    public String list(@RequestParam(value = "kind", required = false) String kind,
                       @RequestParam(value = "stars", required = false) Integer stars,
                       @RequestParam(value = "dept", required = false) String dept,
                       @RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        model.addAttribute("page", service.page(kind, stars, dept, page));
        model.addAttribute("summary", service.summary());
        model.addAttribute("depts", UserService.DEPTS);
        model.addAttribute("kind", kind);
        model.addAttribute("stars", stars);
        model.addAttribute("dept", dept);
        return "rating/list";
    }
}
