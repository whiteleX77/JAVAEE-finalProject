package com.uav.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.dao.RatingDao;
import com.uav.entity.Finding;
import com.uav.entity.Rating;
import com.uav.entity.ServiceOrder;
import com.uav.entity.User;
import com.uav.service.FindingService;
import com.uav.service.OrderService;
import com.uav.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class RatingServiceImpl implements RatingService {
    @Autowired
    private RatingDao dao;
    @Autowired
    private OrderService orders;
    @Autowired
    private FindingService findings;

    @Override
    @Log("评价配送")
    public void rateOrder(int orderId, Integer stars, String comment, User u) {
        ServiceOrder o = orders.mine(orderId, u.getId());
        if (!"DONE".equals(o.getStatus())) {
            throw new BizException("签收以后才能评价");
        }
        save(orderId, null, stars, comment, u);
    }

    @Override
    @Log("评价上报处理")
    public void rateFinding(int findingId, Integer stars, String comment, User u) {
        Finding f = findings.mine(findingId, u.getId());
        if (!Set.of("DONE", "CHECKED", "FALSE").contains(f.getStatus())) {
            throw new BizException("处理完或核实完以后才能评价");
        }
        save(null, findingId, stars, comment, u);
    }

    @Override
    public PageInfo<Rating> page(String kind, Integer stars, String dept, int page) {
        PageHelper.startPage(page, 10);
        return new PageInfo<>(dao.find(kind, stars, dept, null));
    }

    @Override
    public List<Rating> mine(int userId) {
        return dao.find(null, null, null, userId);
    }

    @Override
    public List<Map<String, Object>> summary() {
        return dao.summary();
    }

    private void save(Integer orderId, Integer findingId, Integer stars, String comment, User u) {
        if (stars == null || stars < 1 || stars > 5) {
            throw new BizException("请选 1 到 5 星");
        }
        if (comment != null && comment.length() > 255) {
            throw new BizException("评语最多 255 个字");
        }
        if (dao.countFor(orderId, findingId) > 0) {
            throw new BizException("已经评价过了");
        }
        Rating r = new Rating();
        r.setUserId(u.getId());
        r.setOrderId(orderId);
        r.setFindingId(findingId);
        r.setStars(stars);
        r.setComment(comment == null || comment.isBlank() ? null : comment.trim());
        dao.insert(r);
    }
}
