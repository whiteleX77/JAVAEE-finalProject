package com.uav.dao;

import com.uav.entity.Rating;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface RatingDao {
    List<Rating> find(@Param("kind") String kind, @Param("stars") Integer stars, @Param("dept") String dept,
                      @Param("userId") Integer userId);

    List<Map<String, Object>> summary();

    int countFor(@Param("orderId") Integer orderId, @Param("findingId") Integer findingId);

    int insert(Rating r);
}
