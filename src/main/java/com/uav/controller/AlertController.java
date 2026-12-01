package com.uav.controller;

import com.uav.common.BizException;
import com.uav.entity.User;
import com.uav.service.AlertService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;

@Controller
@RequestMapping("/alerts")
public class AlertController {
    @Autowired
    private AlertService service;

    @GetMapping
    public String list(@RequestParam(value = "type", required = false) String type,
                       @RequestParam(value = "level", required = false) String level,
                       @RequestParam(value = "status", required = false) String status,
                       @RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        model.addAttribute("page", service.page(type, level, status, page));
        model.addAttribute("type", type);
        model.addAttribute("level", level);
        model.addAttribute("status", status);
        return "alert/list";
    }

    @PostMapping("/{id}/close")
    public String close(@PathVariable("id") int id, @RequestParam(value = "note", required = false) String note,
                        @RequestHeader(value = "Referer", required = false) String back, HttpSession session,
                        RedirectAttributes ra) {
        User user = (User) session.getAttribute("user");
        try {
            service.close(id, user.getId(), note);
            ra.addFlashAttribute("msg", "已处理");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + local(back);
    }

    private String local(String back) {
        try {
            URI u = URI.create(back);
            String path = u.getRawPath();
            if (path == null || !path.startsWith("/") || path.startsWith("//")) {
                return "/alerts";
            }
            return u.getRawQuery() == null ? path : path + "?" + u.getRawQuery();
        } catch (RuntimeException e) {
            return "/alerts";
        }
    }
}
