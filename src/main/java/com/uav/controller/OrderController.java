package com.uav.controller;

import com.uav.common.BizException;
import com.uav.entity.ServiceOrder;
import com.uav.entity.User;
import com.uav.service.MissionService;
import com.uav.service.OrderService;
import com.uav.service.UserService;
import com.uav.service.ZoneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
public class OrderController {
    @Autowired
    private OrderService service;
    @Autowired
    private MissionService missions;
    @Autowired
    private ZoneService zones;

    @GetMapping
    public String list(@RequestParam(value = "status", required = false) String status,
                       @RequestParam(value = "category", required = false) String category,
                       @RequestParam(value = "dept", required = false) String dept,
                       @RequestParam(value = "kw", required = false) String kw,
                       @RequestParam(value = "page", defaultValue = "1") int page, @SessionAttribute("user") User user,
                       Model model) {
        if (dept == null && "OPERATOR".equals(user.getRole())) {
            dept = user.getDept();
        }
        model.addAttribute("page", service.page(status, category, dept, kw, page));
        model.addAttribute("catalog", OrderService.CATALOG);
        model.addAttribute("depts", UserService.DEPTS);
        model.addAttribute("status", status);
        model.addAttribute("category", category);
        model.addAttribute("dept", dept);
        model.addAttribute("kw", kw);
        return "order/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable("id") int id, Model model) {
        ServiceOrder o = service.get(id);
        model.addAttribute("o", o);
        model.addAttribute("zones", zones.enabled());
        model.addAttribute("flights", missions.byOrder(id));
        if ("QUEUED".equals(o.getStatus())) {
            model.addAttribute("ahead", service.ahead(id));
            try {
                model.addAttribute("choice", service.preview(id));
            } catch (BizException e) {
                model.addAttribute("choiceError", e.getMessage());
            }
            if (o.getUrgent()) {
                model.addAttribute("options", service.options(id));
            }
        }
        if (o.getMissionId() != null) {
            model.addAttribute("planned", missions.plan(missions.get(o.getMissionId())).svg());
        }
        return "order/detail";
    }

    @PostMapping("/{id}/{action:accept|assign|unassign|takeoff}")
    public String act(@PathVariable("id") int id, @PathVariable("action") String action,
                      @SessionAttribute("user") User user, RedirectAttributes ra) {
        try {
            switch (action) {
                case "accept" -> service.accept(id, user);
                case "assign" -> service.assign(id, user);
                case "unassign" -> service.unassign(id, user);
                default -> service.takeoff(id, user);
            }
            ServiceOrder o = service.get(id);
            ra.addFlashAttribute("msg", switch (action) {
                case "accept" -> "已受理 " + o.getCode() + "，进入排队";
                case "assign" -> "已派 " + o.getDroneCode() + "，装好货后点“装货完成，起飞”";
                case "unassign" -> "已撤回派单，" + o.getCode() + " 重新排队";
                default -> o.getDroneCode() + " 已起飞，点顶部的“监控”可以看实时飞行";
            });
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable("id") int id, @RequestParam(value = "note", required = false) String note,
                         @SessionAttribute("user") User user, RedirectAttributes ra) {
        try {
            service.reject(id, note, user);
            ra.addFlashAttribute("msg", "已退回，申请人会收到通知");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    @PostMapping("/{id}/preempt")
    public String preempt(@PathVariable("id") int id,
                          @RequestParam(value = "victimId", required = false) Integer victimId,
                          @RequestParam(value = "reason", required = false) String reason,
                          @SessionAttribute("user") User user, RedirectAttributes ra) {
        try {
            if (victimId == null) {
                throw new BizException("请选择要顺延的服务单");
            }
            service.preempt(id, victimId, reason, user);
            ra.addFlashAttribute("msg", "已改派 " + service.get(id).getDroneCode() + "，被顺延的申请人和值班员已收到通知");
        } catch (BizException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }
}
