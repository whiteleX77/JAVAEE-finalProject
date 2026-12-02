package com.uav.controller;

import com.uav.common.BizException;
import com.uav.entity.Drone;
import com.uav.entity.Mission;
import com.uav.entity.Route;
import com.uav.entity.Telemetry;
import com.uav.entity.User;
import com.uav.entity.Weather;
import com.uav.service.AlertService;
import com.uav.service.DroneService;
import com.uav.service.FindingService;
import com.uav.service.MissionService;
import com.uav.service.RouteService;
import com.uav.service.WeatherService;
import com.uav.service.ZoneService;
import com.uav.sim.FlightPath;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;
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
                       @RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        model.addAttribute("page", service.page(kw, status, droneId, page));
        model.addAttribute("drones", service.drones());
        model.addAttribute("kw", kw);
        model.addAttribute("status", status);
        model.addAttribute("droneId", droneId);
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
    public String save(@ModelAttribute Mission mission, HttpSession session, Model model, RedirectAttributes ra) {
        User user = (User) session.getAttribute("user");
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
        Route r = routes.get(m.getRouteId());
        Drone d = drones.get(m.getDroneId());
        List<Telemetry> track = service.track(id);
        model.addAttribute("mission", m);
        model.addAttribute("route", r);
        model.addAttribute("drone", d);
        model.addAttribute("zones", zones.enabled());
        model.addAttribute("alerts", alerts.byMission(id));
        model.addAttribute("findings", findings.byMission(id));
        model.addAttribute("planned", FlightPath.of(r, d).stream()
                .map(p -> Math.round(p[0]) + "," + Math.round(p[1])).collect(Collectors.joining(" ")));
        model.addAttribute("track", track.stream().map(t -> t.getX() + "," + t.getY())
                .collect(Collectors.joining(" ")));
        model.addAttribute("points", track.size());
        Weather w = m.getWeatherId() == null ? weather.current() : weather.get(m.getWeatherId());
        model.addAttribute("weather", w);
        try {
            model.addAttribute("risk", service.assess(m.getRouteId(), m.getDroneId(), w));
        } catch (BizException e) {
            model.addAttribute("riskError", e.getMessage());
        }
        return "mission/detail";
    }

    @PostMapping("/{id}/start")
    public String start(@PathVariable("id") int id, @RequestHeader(value = "Referer", required = false) String referer,
                        HttpServletRequest req, RedirectAttributes ra) {
        String from = local(referer, req.getContextPath());
        boolean monitor = from.equals("/monitor");
        boolean list = from.equals("/missions") || from.startsWith("/missions?");
        try {
            service.start(id);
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

    private String local(String referer, String ctx) {
        try {
            URI u = URI.create(referer);
            String path = u.getRawPath();
            if (path == null || !path.startsWith(ctx + "/")) {
                return "";
            }
            path = path.substring(ctx.length());
            return u.getRawQuery() == null ? path : path + "?" + u.getRawQuery();
        } catch (RuntimeException e) {
            return "";
        }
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
        model.addAttribute("zones", zones.enabled());
        return "mission/form";
    }
}
