package com.uav.controller;

import com.uav.common.BizException;
import com.uav.common.Geo;
import com.uav.entity.Finding;
import com.uav.entity.Telemetry;
import com.uav.entity.User;
import com.uav.interceptor.Admin;
import com.uav.service.FindingService;
import com.uav.service.MissionService;
import com.uav.service.ZoneService;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/findings")
public class FindingController {
    @Autowired
    private FindingService service;
    @Autowired
    private MissionService missions;
    @Autowired
    private ZoneService zones;

    @GetMapping
    public String list(@RequestParam(value = "category", required = false) String category,
                       @RequestParam(value = "status", required = false) String status,
                       @RequestParam(value = "dept", required = false) String dept,
                       @RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        model.addAttribute("page", service.page(category, status, dept, page));
        model.addAttribute("marks", service.all(category, status, dept));
        model.addAttribute("zones", zones.enabled());
        model.addAttribute("categories", FindingService.CATEGORIES);
        model.addAttribute("depts", FindingService.DEPTS);
        model.addAttribute("category", category);
        model.addAttribute("status", status);
        model.addAttribute("dept", dept);
        return "finding/list";
    }

    @GetMapping("/new")
    public String create(@RequestParam(value = "missionId", required = false) Integer missionId, Model model) {
        Finding f = new Finding();
        f.setMissionId(missionId);
        f.setDept(FindingService.DEPTS.get(0));
        if (missionId != null) {
            List<Telemetry> track = missions.track(missionId);
            if (!track.isEmpty()) {
                f.setLng(track.get(track.size() - 1).getLng());
                f.setLat(track.get(track.size() - 1).getLat());
            }
        }
        return form(f, model);
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Finding finding,
                       @RequestParam(value = "file", required = false) MultipartFile file,
                       HttpSession session, Model model, RedirectAttributes ra) {
        User user = (User) session.getAttribute("user");
        boolean add = finding.getId() == null;
        try {
            if (add) {
                service.report(finding, file, user.getId());
            } else {
                service.update(finding, file);
            }
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            return form(finding, model);
        }
        ra.addFlashAttribute("msg", add ? "已上报，等待" + finding.getDept() + "处理" : "已保存修改");
        return "redirect:/findings/" + finding.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable("id") int id, Model model) {
        model.addAttribute("f", service.get(id));
        model.addAttribute("zones", zones.enabled());
        return "finding/detail";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable("id") int id, Model model, RedirectAttributes ra) {
        Finding f = service.get(id);
        if (!"NEW".equals(f.getStatus())) {
            ra.addFlashAttribute("error", "这条发现已经开始处理，不能再修改");
            return "redirect:/findings/" + id;
        }
        return form(f, model);
    }

    @Admin
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") int id, RedirectAttributes ra) {
        try {
            service.delete(id);
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/findings/" + id;
        }
        ra.addFlashAttribute("msg", "已删除");
        return "redirect:/findings";
    }

    @PostMapping("/{id}/{action:start|done}")
    public String move(@PathVariable("id") int id, @PathVariable("action") String action,
                       @RequestParam(value = "note", required = false) String note, RedirectAttributes ra) {
        return step(id, action, note, ra);
    }

    @Admin
    @PostMapping("/{id}/{action:check|reject}")
    public String review(@PathVariable("id") int id, @PathVariable("action") String action,
                         @RequestParam(value = "note", required = false) String note, RedirectAttributes ra) {
        return step(id, action, note, ra);
    }

    private String step(int id, String action, String note, RedirectAttributes ra) {
        try {
            service.move(id, action, note);
            ra.addFlashAttribute("msg", "已更新状态");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/findings/" + id;
    }

    private String form(Finding f, Model model) {
        if (f.getLng() == null || f.getLat() == null) {
            f.setLng(Geo.lng(1300));
            f.setLat(Geo.lat(560));
        }
        model.addAttribute("f", f);
        model.addAttribute("missions", missions.flown());
        model.addAttribute("zones", zones.enabled());
        model.addAttribute("categories", FindingService.CATEGORIES);
        model.addAttribute("depts", FindingService.DEPTS);
        return "finding/form";
    }
}
