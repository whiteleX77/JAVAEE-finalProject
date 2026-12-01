package com.uav.controller;

import com.uav.common.BizException;
import com.uav.entity.NoFlyZone;
import com.uav.interceptor.Admin;
import com.uav.service.ZoneService;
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

import java.util.List;

@Controller
@RequestMapping("/zones")
public class ZoneController {
    @Autowired
    private ZoneService service;

    @GetMapping
    public String list(@RequestParam(value = "kw", required = false) String kw,
                       @RequestParam(value = "enabled", required = false) Boolean enabled, Model model) {
        List<NoFlyZone> zones = service.find(kw, enabled);
        model.addAttribute("zones", zones);
        model.addAttribute("on", zones.stream().filter(z -> Boolean.TRUE.equals(z.getEnabled())).count());
        model.addAttribute("kw", kw);
        model.addAttribute("enabled", enabled);
        return "zone/list";
    }

    @Admin
    @GetMapping("/new")
    public String create(Model model) {
        NoFlyZone z = new NoFlyZone();
        z.setRadius(60);
        z.setEnabled(true);
        return form(z, model);
    }

    @Admin
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable("id") int id, Model model) {
        return form(service.get(id), model);
    }

    @Admin
    @PostMapping("/save")
    public String save(@ModelAttribute NoFlyZone zone, Model model, RedirectAttributes ra) {
        try {
            service.save(zone);
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            return form(zone, model);
        }
        ra.addFlashAttribute("msg", "已保存 " + zone.getCode());
        return "redirect:/zones";
    }

    @Admin
    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable("id") int id) {
        service.toggle(id);
        return "redirect:/zones";
    }

    @Admin
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") int id, RedirectAttributes ra) {
        service.delete(id);
        ra.addFlashAttribute("msg", "已删除");
        return "redirect:/zones";
    }

    private String form(NoFlyZone z, Model model) {
        model.addAttribute("zone", z);
        model.addAttribute("zones", service.enabled().stream().filter(o -> !o.getId().equals(z.getId())).toList());
        return "zone/form";
    }
}
