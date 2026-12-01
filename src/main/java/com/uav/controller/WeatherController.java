package com.uav.controller;

import com.uav.common.BizException;
import com.uav.entity.User;
import com.uav.entity.Weather;
import com.uav.service.WeatherService;
import com.uav.sim.Turbulence;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/weather")
public class WeatherController {
    @Autowired
    private WeatherService service;

    @GetMapping
    public String list(@RequestParam(value = "turbulence", required = false) String turbulence,
                       @RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        Weather w = service.current();
        model.addAttribute("current", w);
        if (w != null) {
            model.addAttribute("sigma", Turbulence.sigma(w.getTurbulence(), 60));
            model.addAttribute("scale", Turbulence.scale(60));
        }
        model.addAttribute("page", service.page(turbulence, page));
        model.addAttribute("turbulence", turbulence);
        return "weather/list";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Weather weather, HttpSession session, RedirectAttributes ra) {
        User user = (User) session.getAttribute("user");
        try {
            service.record(weather, user.getId());
            ra.addFlashAttribute("msg", "已录入当前风况");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/weather";
    }
}
