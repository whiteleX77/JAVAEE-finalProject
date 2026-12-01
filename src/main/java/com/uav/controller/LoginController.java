package com.uav.controller;

import com.uav.common.BizException;
import com.uav.service.UserService;
import com.uav.service.ZoneService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {
    @Autowired
    private UserService users;
    @Autowired
    private ZoneService zones;

    @GetMapping("/")
    public String home() {
        return "redirect:/monitor";
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("zones", zones.enabled());
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam("username") String username, @RequestParam("password") String password,
                        HttpSession session, Model model) {
        try {
            session.setAttribute("user", users.login(username.trim(), password));
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", username);
            return loginPage(model);
        }
        return "redirect:/";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
