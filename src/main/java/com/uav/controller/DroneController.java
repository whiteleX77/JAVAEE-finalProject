package com.uav.controller;

import com.uav.common.BizException;
import com.uav.entity.Drone;
import com.uav.interceptor.Admin;
import com.uav.service.DroneService;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/drones")
public class DroneController {
    @Autowired
    private DroneService service;
    @Autowired
    private ZoneService zones;

    @GetMapping
    public String list(@RequestParam(value = "kw", required = false) String kw,
                       @RequestParam(value = "modelId", required = false) Integer modelId,
                       @RequestParam(value = "status", required = false) String status,
                       @RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        model.addAttribute("page", service.page(kw, modelId, status, page));
        model.addAttribute("models", service.models());
        model.addAttribute("kw", kw);
        model.addAttribute("modelId", modelId);
        model.addAttribute("status", status);
        return "drone/list";
    }

    @Admin
    @GetMapping("/new")
    public String create(Model model) {
        Drone d = new Drone();
        d.setStatus("IDLE");
        d.setDuties("PATROL");
        d.setBatteryCycles(0);
        return form(d, model);
    }

    @Admin
    @GetMapping("/{id}/edit")
    public String edit(@PathVariable("id") int id, Model model) {
        return form(service.get(id), model);
    }

    @Admin
    @PostMapping("/save")
    public String save(@ModelAttribute Drone drone, @RequestParam(value = "file", required = false) MultipartFile file,
                       @RequestParam(value = "duty", required = false) List<String> duty, Model model,
                       RedirectAttributes ra) {
        drone.setDuties(duty == null ? null : String.join(",", duty));
        try {
            service.save(drone, file);
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            return form(drone, model);
        }
        ra.addFlashAttribute("msg", "已保存 " + drone.getCode());
        return "redirect:/drones";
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
        return "redirect:/drones";
    }

    private String form(Drone d, Model model) {
        model.addAttribute("drone", d);
        model.addAttribute("models", service.models());
        model.addAttribute("zones", zones.enabled());
        return "drone/form";
    }
}
