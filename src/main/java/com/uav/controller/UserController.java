package com.uav.controller;

import com.uav.common.BizException;
import com.uav.entity.User;
import com.uav.interceptor.Admin;
import com.uav.service.PlaceService;
import com.uav.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@Admin
@RequestMapping("/users")
public class UserController {
    @Autowired
    private UserService service;
    @Autowired
    private PlaceService places;

    @GetMapping
    public String list(@RequestParam(value = "kw", required = false) String kw,
                       @RequestParam(value = "role", required = false) String role,
                       @RequestParam(value = "enabled", required = false) Boolean enabled,
                       @RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        model.addAttribute("page", service.page(kw, role, enabled, page));
        model.addAttribute("kw", kw);
        model.addAttribute("role", role);
        model.addAttribute("enabled", enabled);
        return "user/list";
    }

    @GetMapping("/new")
    public String create(Model model) {
        User u = new User();
        u.setRole("OPERATOR");
        return form(u, model);
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable("id") int id, Model model) {
        return form(service.get(id), model);
    }

    @PostMapping("/save")
    public String save(@ModelAttribute User user, @RequestParam(value = "pwd", required = false) String pwd,
                       @SessionAttribute("user") User me, Model model, RedirectAttributes ra) {
        try {
            service.save(user, pwd, me.getId());
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            return form(user, model);
        }
        ra.addFlashAttribute("msg", "已保存账号 " + user.getUsername());
        return "redirect:/users";
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable("id") int id, @SessionAttribute("user") User me, RedirectAttributes ra) {
        try {
            service.toggle(id, me.getId());
            ra.addFlashAttribute("msg", "已更新账号状态");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/users";
    }

    private String form(User u, Model model) {
        model.addAttribute("u", u);
        model.addAttribute("depts", UserService.DEPTS);
        model.addAttribute("studentPlaces", places.targets("STUDENT"));
        model.addAttribute("teacherPlaces", places.targets("TEACHER"));
        return "user/form";
    }
}
