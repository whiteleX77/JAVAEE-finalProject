package com.uav.service;

import com.github.pagehelper.PageInfo;
import com.uav.entity.Rating;
import com.uav.entity.User;

import java.util.List;
import java.util.Map;

public interface RatingService {
    void rateOrder(int orderId, Integer stars, String comment, User u);

    void rateFinding(int findingId, Integer stars, String comment, User u);

    PageInfo<Rating> page(String kind, Integer stars, String dept, int page);

    List<Rating> mine(int userId);

    List<Map<String, Object>> summary();
}
