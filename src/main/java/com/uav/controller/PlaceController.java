package com.uav.controller;

import com.uav.common.BizException;
import com.uav.common.Geo;
import com.uav.entity.Place;
import com.uav.interceptor.Admin;
import com.uav.service.PlaceService;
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

@Controller
@RequestMapping("/places")
public class PlaceController {
    @Autowired
    private PlaceService service;
    @Autowired
    private ZoneService zones;

    @GetMapping
    public String list(@RequestParam(value = "kw", required = false) String kw,
                       @RequestParam(value = "type", required = false) String type, Model model) {
        model.addAttribute("list", service.list(kw, type));
        model.addAttribute("types", PlaceService.TYPES);
        model.addAttribute("zones", zones.enabled());
        model.addAttribute("kw", kw);
        model.addAttribute("type", type);
        return "place/list";
    }

    @Admin
    @GetMapping("/new")
    public String create(Model model) {
        Place p = new Place();
        p.setType("宿舍");
        p.setLng(Geo.lng(860));
        p.setLat(Geo.lat(600));
        return form(p, model);
    }

    @Admin
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable("id") int id, Model model) {
        return form(service.get(id), model);
    }

    @Admin
    @PostMapping("/save")
    public String save(@ModelAttribute Place place, Model model, RedirectAttributes ra) {
        try {
            service.save(place);
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            return form(place, model);
        }
        ra.addFlashAttribute("msg", "已保存 " + place.getName());
        return "redirect:/places";
    }

    @Admin
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") int id, RedirectAttributes ra) {
        try {
            service.delete(id);
            ra.addFlashAttribute("msg", "已删除");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/places";
    }

    private String form(Place p, Model model) {
        model.addAttribute("p", p);
        model.addAttribute("types", PlaceService.TYPES);
        model.addAttribute("zones", zones.enabled());
        return "place/form";
    }
}
