package com.uav.controller;

import com.uav.common.BizException;
import com.uav.common.Referer;
import com.uav.entity.Drone;
import com.uav.entity.Mission;
import com.uav.entity.Telemetry;
import com.uav.entity.User;
import com.uav.service.AlertService;
import com.uav.service.DroneService;
import com.uav.service.FindingService;
import com.uav.service.MissionService;
import com.uav.service.RouteService;
import com.uav.service.WeatherService;
import com.uav.service.ZoneService;
import com.uav.sim.Plan;
import jakarta.servlet.http.HttpServletRequest;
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
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/missions")
public class MissionController {
    @Autowired
    private MissionService service;
    @Autowired
    private RouteService routes;
    @Autowired
    private DroneService drones;
    @Autowired
    private WeatherService weather;
    @Autowired
    private AlertService alerts;
    @Autowired
    private ZoneService zones;
    @Autowired
    private FindingService findings;

    @GetMapping
    public String list(@RequestParam(value = "kw", required = false) String kw,
                       @RequestParam(value = "status", required = false) String status,
                       @RequestParam(value = "droneId", required = false) Integer droneId,
                       @RequestParam(value = "type", required = false) String type,
                       @RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        model.addAttribute("page", service.page(kw, status, droneId, type, page));
        model.addAttribute("drones", service.drones());
        model.addAttribute("kw", kw);
        model.addAttribute("status", status);
        model.addAttribute("droneId", droneId);
        model.addAttribute("type", type);
        return "mission/list";
    }

    @GetMapping("/new")
    public String create(@RequestParam(value = "routeId", required = false) Integer routeId, Model model) {
        Mission m = new Mission();
        m.setRouteId(routeId);
        m.setPlanTime(new Date(System.currentTimeMillis() + 10 * 60 * 1000));
        return form(m, model);
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Mission mission, @SessionAttribute("user") User user, Model model,
                       RedirectAttributes ra) {
        try {
            service.create(mission, user.getId());
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            return form(mission, model);
        }
        ra.addFlashAttribute("msg", "已创建任务 " + mission.getCode());
        return "redirect:/missions/" + mission.getId();
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable("id") int id, Model model) {
        Mission m = service.get(id);
        Drone d = drones.get(m.getDroneId());
        List<Telemetry> track = service.track(id);
        model.addAttribute("mission", m);
        model.addAttribute("route", m.getRouteId() == null ? null : routes.get(m.getRouteId()));
        model.addAttribute("drone", d);
        model.addAttribute("zones", zones.enabled());
        model.addAttribute("alerts", alerts.byMission(id));
        model.addAttribute("findings", findings.byMission(id));
        Plan p = service.plan(m);
        model.addAttribute("planned", p.svg());
        model.addAttribute("notes", p.notes);
        model.addAttribute("track", track.stream().map(t -> t.getX() + "," + t.getY())
                .collect(Collectors.joining(" ")));
        model.addAttribute("points", track.size());
        model.addAttribute("scouted", weather.byMission(id));
        if (m.getWeatherId() != null) {
            model.addAttribute("weather", weather.get(m.getWeatherId()));
        }
        try {
            model.addAttribute("risk", service.assess(m));
        } catch (BizException e) {
            model.addAttribute("riskError", e.getMessage());
        }
        return "mission/detail";
    }

    @PostMapping("/{id}/start")
    public String start(@PathVariable("id") int id, HttpServletRequest req, @SessionAttribute("user") User user,
                        RedirectAttributes ra) {
        String from = Referer.local(req, "");
        boolean monitor = from.equals("/monitor");
        boolean list = from.equals("/missions") || from.startsWith("/missions?");
        try {
            service.start(id, user.getId());
        } catch (BizException e) {
            ra.addFlashAttribute("error", "派发失败，任务保持待执行：" + e.getMessage());
            return "redirect:" + (list ? from : "/missions/" + id);
        }
        String code = service.get(id).getCode();
        if (monitor) {
            ra.addFlashAttribute("msg", "已派发 " + code + "，无人机正在起飞");
            return "redirect:/monitor";
        }
        ra.addFlashAttribute("msg", "已派发 " + code + "，无人机正在起飞，点顶部的“监控”可以看实时飞行");
        return "redirect:" + (list ? from : "/missions");
    }

    @PostMapping("/{id}/abort")
    public String abort(@PathVariable("id") int id, RedirectAttributes ra) {
        try {
            service.abort(id);
            ra.addFlashAttribute("msg", "已下达返航指令");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/missions/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable("id") int id, RedirectAttributes ra) {
        try {
            service.delete(id);
            ra.addFlashAttribute("msg", "已删除");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/missions";
    }

    private String form(Mission m, Model model) {
        model.addAttribute("mission", m);
        model.addAttribute("routes", routes.all());
        model.addAttribute("drones", service.drones());
        model.addAttribute("weather", weather.current());
        model.addAttribute("windZones", weather.zones());
        model.addAttribute("zones", zones.enabled());
        return "mission/form";
    }
}
