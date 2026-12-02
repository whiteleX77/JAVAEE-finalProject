package com.uav.controller;

import com.uav.common.BizException;
import com.uav.entity.Mission;
import com.uav.entity.User;
import com.uav.entity.Weather;
import com.uav.service.ForecastService;
import com.uav.service.MissionService;
import com.uav.service.WeatherService;
import com.uav.sim.Gust;
import com.uav.sim.Plan;
import com.uav.sim.WindField;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/weather")
public class WeatherController {
    @Autowired
    private WeatherService service;
    @Autowired
    private ForecastService forecasts;
    @Autowired
    private MissionService missions;

    @GetMapping
    public String list(@RequestParam(value = "turbulence", required = false) String turbulence,
                       @RequestParam(value = "source", required = false) String source,
                       @RequestParam(value = "page", defaultValue = "1") int page, Model model) {
        Weather w = service.current();
        model.addAttribute("current", w);
        if (w != null) {
            model.addAttribute("sigma", Gust.sigma(w.getTurbulence()));
        }
        model.addAttribute("windZones", service.zones());
        model.addAttribute("scout", service.lastScout());
        model.addAttribute("scoutedToday", service.scoutedToday());
        model.addAttribute("forecast", forecasts.upcoming(30));
        model.addAttribute("fetched", forecasts.lastFetch());
        model.addAttribute("alpha", WindField.toHeight(1, 60));
        model.addAttribute("limit", Plan.DROP_WIND);
        model.addAttribute("page", service.page(turbulence, source, page));
        model.addAttribute("turbulence", turbulence);
        model.addAttribute("source", source);
        return "weather/list";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Weather weather, @SessionAttribute("user") User user, RedirectAttributes ra) {
        try {
            service.record(weather, user.getId());
            ra.addFlashAttribute("msg", "已录入" + weather.getZoneName() + "风况");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/weather";
    }

    @PostMapping("/scout")
    public String scout(@SessionAttribute("user") User user, RedirectAttributes ra) {
        try {
            Mission m = missions.scout(user.getId());
            ra.addFlashAttribute("msg", m.getDroneCode() + " 已起飞做气象侦察，飞完一圈后自动写入西区、中区、东区和全校风况");
        } catch (BizException e) {
            ra.addFlashAttribute("error", "气象侦察没有派出：" + e.getMessage());
        }
        return "redirect:/weather";
    }

    @PostMapping("/forecast")
    public String forecast(RedirectAttributes ra) {
        try {
            int n = forecasts.fetch();
            ra.addFlashAttribute("msg", "已获取逐小时天气预报 " + n + " 条，覆盖未来两天");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/weather";
    }
}
