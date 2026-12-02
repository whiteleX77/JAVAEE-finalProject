package com.uav.controller;

import com.uav.common.BizException;
import com.uav.entity.User;
import com.uav.service.UserService;
import com.uav.service.ZoneService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {
    @Autowired
    private UserService users;
    @Autowired
    private ZoneService zones;

    @GetMapping("/")
    public String home(@SessionAttribute("user") User user) {
        return user.isStaff() ? "redirect:/monitor" : "redirect:/me";
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("zones", zones.enabled());
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam("username") String username, @RequestParam("password") String password,
                        HttpServletRequest req, Model model) {
        try {
            User user = users.login(username.trim(), password);
            req.getSession();
            req.changeSessionId();
            req.getSession().setAttribute("user", user);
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

    @GetMapping("/password")
    public String passwordPage() {
        return "password";
    }

    @PostMapping("/password")
    public String password(@RequestParam("old") String old, @RequestParam("now") String now,
                           @RequestParam("again") String again, @SessionAttribute("user") User me, Model model,
                           RedirectAttributes ra) {
        try {
            if (!now.equals(again)) {
                throw new BizException("两次输入的新密码不一样");
            }
            users.changePassword(me.getId(), old, now);
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            return "password";
        }
        ra.addFlashAttribute("msg", "密码已修改，下次登录用新密码");
        return "redirect:/password";
    }
}
