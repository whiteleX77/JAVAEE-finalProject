package com.uav.controller;

import com.uav.common.BizException;
import com.uav.entity.Route;
import com.uav.entity.User;
import com.uav.service.RouteService;
import com.uav.service.ZoneService;
import com.uav.service.impl.RouteServiceImpl;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/routes")
public class RouteController {
    @Autowired
    private RouteService service;
    @Autowired
    private ZoneService zones;

    @GetMapping
    public String list(@RequestParam(value = "kw", required = false) String kw,
                       @RequestParam(value = "purpose", required = false) String purpose, Model model) {
        model.addAttribute("routes", service.find(kw, purpose));
        model.addAttribute("shapes", service.all());
        model.addAttribute("zones", zones.enabled());
        model.addAttribute("purposes", RouteServiceImpl.PURPOSES);
        model.addAttribute("kw", kw);
        model.addAttribute("purpose", purpose);
        return "route/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable("id") int id, Model model) {
        model.addAttribute("route", service.get(id));
        model.addAttribute("zones", zones.enabled());
        return "route/detail";
    }

    @GetMapping("/new")
    public String create(Model model) {
        Route r = new Route();
        r.setAltitude(60);
        r.setSpeed(8.0);
        r.setPurpose(RouteServiceImpl.PURPOSES.get(0));
        return form(r, null, model);
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable("id") int id, Model model) {
        Route r = service.get(id);
        return form(r, r.getPointsText(), model);
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Route route, @RequestParam(value = "points", required = false) String points,
                       HttpSession session, Model model, RedirectAttributes ra) {
        User user = (User) session.getAttribute("user");
        try {
            service.save(route, points, user.getId());
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            return form(route, points, model);
        }
        ra.addFlashAttribute("msg", "已保存航线「" + route.getName() + "」");
        return "redirect:/routes/" + route.getId();
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") int id, RedirectAttributes ra) {
        try {
            service.delete(id);
            ra.addFlashAttribute("msg", "已删除");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/routes";
    }

    private String form(Route r, String points, Model model) {
        model.addAttribute("route", r);
        model.addAttribute("points", points);
        model.addAttribute("zones", zones.enabled());
        model.addAttribute("purposes", RouteServiceImpl.PURPOSES);
        return "route/form";
    }
}
