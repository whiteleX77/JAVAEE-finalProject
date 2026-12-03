package com.uav.controller;

import com.uav.common.BizException;
import com.uav.entity.User;
import com.uav.service.PlaceService;
import com.uav.service.UserService;
import com.uav.service.ZoneService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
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
    @Autowired
    private PlaceService places;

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
            enter(req, users.login(username.trim(), password));
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", username);
            return loginPage(model);
        }
        return "redirect:/";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        User u = new User();
        u.setRole("STUDENT");
        return registerForm(u, model);
    }

    @PostMapping("/register")
    public String register(@ModelAttribute User user, @RequestParam(value = "pwd", required = false) String pwd,
                           @RequestParam(value = "again", required = false) String again, HttpServletRequest req,
                           Model model, RedirectAttributes ra) {
        try {
            user.setId(null);
            users.register(user, pwd, again);
            enter(req, users.login(user.getUsername(), pwd));
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            return registerForm(user, model);
        }
        ra.addFlashAttribute("msg", "注册成功，已经登录。以后用账号 " + user.getUsername() + " 登录");
        return "redirect:/me";
    }

    private String registerForm(User u, Model model) {
        model.addAttribute("u", u);
        model.addAttribute("admin", users.contact());
        model.addAttribute("studentPlaces", places.targets("STUDENT"));
        model.addAttribute("teacherPlaces", places.targets("TEACHER"));
        model.addAttribute("zones", zones.enabled());
        return "register";
    }

    private static void enter(HttpServletRequest req, User user) {
        req.getSession();
        req.changeSessionId();
        req.getSession().setAttribute("user", user);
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
