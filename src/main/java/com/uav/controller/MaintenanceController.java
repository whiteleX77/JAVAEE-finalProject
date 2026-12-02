package com.uav.controller;

import com.uav.common.BizException;
import com.uav.entity.Drone;
import com.uav.entity.Maintenance;
import com.uav.entity.User;
import com.uav.interceptor.Admin;
import com.uav.service.DroneService;
import com.uav.service.MaintenanceService;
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

import java.util.Date;

@Controller
@RequestMapping("/maintenance")
public class MaintenanceController {
    @Autowired
    private MaintenanceService service;
    @Autowired
    private DroneService drones;

    @GetMapping
    public String list(@RequestParam(value = "droneId", required = false) Integer droneId,
                       @RequestParam(value = "type", required = false) String type,
                       @RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        model.addAttribute("page", service.page(droneId, type, page));
        model.addAttribute("drones", drones.all());
        model.addAttribute("types", MaintenanceService.TYPES);
        model.addAttribute("droneId", droneId);
        model.addAttribute("type", type);
        return "maintenance/list";
    }

    @GetMapping("/new")
    public String create(@RequestParam(value = "droneId", required = false) Integer droneId, Model model) {
        Maintenance m = new Maintenance();
        m.setDroneId(droneId);
        m.setType(MaintenanceService.TYPES.get(0));
        m.setDoneOn(new Date());
        String after = "IDLE";
        if (droneId != null) {
            Drone d = drones.get(droneId);
            after = "FLYING".equals(d.getStatus()) ? "IDLE" : d.getStatus();
        }
        return form(m, after, model);
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable("id") int id, Model model) {
        return form(service.get(id), null, model);
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Maintenance m, @RequestParam(value = "after", required = false) String after,
                       @SessionAttribute("user") User user, Model model, RedirectAttributes ra) {
        boolean add = m.getId() == null;
        try {
            if (add) {
                service.add(m, after, user.getId());
            } else {
                service.update(m);
            }
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            return form(add ? m : merge(m), after, model);
        }
        ra.addFlashAttribute("msg", add ? "已登记维保记录" : "已保存修改");
        return "redirect:/maintenance";
    }

    @Admin
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") int id, RedirectAttributes ra) {
        service.delete(id);
        ra.addFlashAttribute("msg", "已删除维保记录");
        return "redirect:/maintenance";
    }

    private Maintenance merge(Maintenance m) {
        Maintenance old = service.get(m.getId());
        old.setContent(m.getContent());
        old.setCost(m.getCost());
        old.setDoneOn(m.getDoneOn());
        return old;
    }

    private String form(Maintenance m, String after, Model model) {
        model.addAttribute("m", m);
        model.addAttribute("after", after);
        model.addAttribute("drones", drones.all());
        model.addAttribute("types", MaintenanceService.TYPES);
        return "maintenance/form";
    }
}
