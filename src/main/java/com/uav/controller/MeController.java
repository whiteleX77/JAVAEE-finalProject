package com.uav.controller;

import com.uav.common.BizException;
import com.uav.common.Geo;
import com.uav.common.NotFoundException;
import com.uav.common.Result;
import com.uav.entity.Finding;
import com.uav.entity.Mission;
import com.uav.entity.ServiceOrder;
import com.uav.entity.User;
import com.uav.service.FindingService;
import com.uav.service.MissionService;
import com.uav.service.NoticeService;
import com.uav.service.OrderService;
import com.uav.service.PlaceService;
import com.uav.service.RatingService;
import com.uav.service.UserService;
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
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/me")
public class MeController {
    @Autowired
    private OrderService orders;
    @Autowired
    private FindingService findings;
    @Autowired
    private MissionService missions;
    @Autowired
    private RatingService ratings;
    @Autowired
    private NoticeService notices;
    @Autowired
    private PlaceService places;
    @Autowired
    private UserService users;
    @Autowired
    private ZoneService zones;

    @GetMapping
    public String home(@SessionAttribute("user") User me, Model model) {
        List<ServiceOrder> all = orders.mine(me.getId());
        model.addAttribute("open", all.stream().filter(ServiceOrder::isOpen).toList());
        model.addAttribute("done", all.stream().filter(o -> !o.isOpen()).limit(5).toList());
        model.addAttribute("reports", findings.mine(me.getId()).stream().limit(5).toList());
        model.addAttribute("notices", notices.mine(me.getId()).stream().limit(5).toList());
        model.addAttribute("catalog", orders.catalog(me));
        model.addAttribute("targets", places.targets(me.getRole()));
        return "me/home";
    }

    @PostMapping("/place")
    public String place(@RequestParam(value = "placeId", required = false) Integer placeId,
                        @SessionAttribute("user") User me, RedirectAttributes ra) {
        try {
            users.setPlace(me.getId(), placeId);
            ra.addFlashAttribute("msg", "已修改默认送达地点");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/me";
    }

    @GetMapping("/orders")
    public String myOrders(@SessionAttribute("user") User me, Model model) {
        model.addAttribute("list", orders.mine(me.getId()));
        return "me/orders";
    }

    @GetMapping("/orders/new")
    public String newOrder(@RequestParam(value = "category", required = false) String category,
                           @SessionAttribute("user") User me, Model model) {
        ServiceOrder o = new ServiceOrder();
        o.setCategory(category == null ? "外卖" : category);
        o.setPlaceId(me.getPlaceId());
        return orderForm(o, me, model);
    }

    @PostMapping("/orders")
    public String submit(@ModelAttribute ServiceOrder order, @SessionAttribute("user") User me, Model model,
                         RedirectAttributes ra) {
        try {
            orders.submit(order, me);
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            return orderForm(order, me, model);
        }
        ra.addFlashAttribute("msg", order.getUrgent() ? "已提交，紧急物资直接排在最前，校医室会马上安排"
                : "已提交，等" + order.getDept() + "受理");
        return "redirect:/me/orders/" + order.getId();
    }

    @GetMapping("/orders/{id}")
    public String order(@PathVariable("id") int id, @SessionAttribute("user") User me, Model model) {
        ServiceOrder o = orders.mine(id, me.getId());
        model.addAttribute("o", o);
        model.addAttribute("zones", zones.enabled());
        model.addAttribute("flights", missions.byOrder(id));
        if ("QUEUED".equals(o.getStatus())) {
            model.addAttribute("ahead", orders.ahead(id));
        }
        return "me/order";
    }

    @PostMapping("/orders/{id}/{action:cancel|receive}")
    public String orderAction(@PathVariable("id") int id, @PathVariable("action") String action,
                              @SessionAttribute("user") User me, RedirectAttributes ra) {
        try {
            if ("cancel".equals(action)) {
                orders.cancel(id, me);
                ra.addFlashAttribute("msg", "已取消");
            } else {
                orders.receive(id, me);
                ra.addFlashAttribute("msg", "已签收，欢迎评价这次配送");
            }
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/me/orders/" + id;
    }

    @PostMapping("/orders/{id}/rate")
    public String rateOrder(@PathVariable("id") int id, @RequestParam(value = "stars", required = false) Integer stars,
                            @RequestParam(value = "comment", required = false) String comment,
                            @SessionAttribute("user") User me, RedirectAttributes ra) {
        try {
            ratings.rateOrder(id, stars, comment, me);
            ra.addFlashAttribute("msg", "谢谢评价");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/me/orders/" + id;
    }

    @GetMapping("/reports")
    public String myReports(@SessionAttribute("user") User me, Model model) {
        model.addAttribute("list", findings.mine(me.getId()));
        model.addAttribute("zones", zones.enabled());
        return "me/reports";
    }

    @GetMapping("/reports/new")
    public String newReport(Model model) {
        Finding f = new Finding();
        f.setCategory("设施损坏");
        f.setLng(Geo.lng(1300));
        f.setLat(Geo.lat(560));
        return reportForm(f, model);
    }

    @PostMapping("/reports")
    public String report(@ModelAttribute Finding finding,
                         @RequestParam(value = "file", required = false) MultipartFile file,
                         @SessionAttribute("user") User me, Model model, RedirectAttributes ra) {
        try {
            findings.submit(finding, file, me);
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            return reportForm(finding, model);
        }
        ra.addFlashAttribute("msg", "已上报给" + finding.getDept() + "，值班员会先派无人机或电话核实");
        return "redirect:/me/reports/" + finding.getId();
    }

    @GetMapping("/reports/{id}")
    public String reportDetail(@PathVariable("id") int id, @SessionAttribute("user") User me, Model model) {
        Finding f = findings.mine(id, me.getId());
        model.addAttribute("f", f);
        model.addAttribute("aids", orders.byFinding(id));
        model.addAttribute("zones", zones.enabled());
        return "me/report";
    }

    @GetMapping("/ratings")
    public String myRatings(@SessionAttribute("user") User me, Model model) {
        model.addAttribute("list", ratings.mine(me.getId()));
        return "me/ratings";
    }

    @PostMapping("/reports/{id}/rate")
    public String rateReport(@PathVariable("id") int id,
                             @RequestParam(value = "stars", required = false) Integer stars,
                             @RequestParam(value = "comment", required = false) String comment,
                             @SessionAttribute("user") User me, RedirectAttributes ra) {
        try {
            ratings.rateFinding(id, stars, comment, me);
            ra.addFlashAttribute("msg", "谢谢评价");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/me/reports/" + id;
    }

    @GetMapping("/flights/{id}")
    public String flight(@PathVariable("id") int id, @SessionAttribute("user") User me, Model model) {
        Mission m = mine(id, me);
        model.addAttribute("mission", m);
        model.addAttribute("zones", zones.enabled());
        model.addAttribute("back", m.getOrderId() != null ? "/me/orders/" + m.getOrderId() : "/me/reports");
        return "me/flight";
    }

    @GetMapping("/flights/{id}/replay")
    @ResponseBody
    public Result replay(@PathVariable("id") int id, @SessionAttribute("user") User me) {
        mine(id, me);
        return Result.ok(missions.replay(id));
    }

    private Mission mine(int id, User me) {
        Mission m = missions.get(id);
        boolean ok = m.getOrderId() != null && orders.get(m.getOrderId()).getUserId().equals(me.getId())
                || findings.mine(me.getId()).stream().anyMatch(f -> Integer.valueOf(id).equals(f.getVerifyMissionId()));
        if (!ok) {
            throw new NotFoundException("找不到这次飞行");
        }
        return m;
    }

    private String orderForm(ServiceOrder o, User me, Model model) {
        model.addAttribute("o", o);
        model.addAttribute("catalog", orders.catalog(me));
        model.addAttribute("canteens", orders.canteens());
        model.addAttribute("targets", places.targets(me.getRole()));
        return "me/order-form";
    }

    private String reportForm(Finding f, Model model) {
        model.addAttribute("f", f);
        model.addAttribute("categories", FindingService.PUBLIC_CATEGORIES);
        model.addAttribute("routing", FindingService.ROUTING);
        model.addAttribute("zones", zones.enabled());
        return "me/report-form";
    }
}
