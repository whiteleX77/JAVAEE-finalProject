package com.uav.dao;

import com.uav.entity.Place;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PlaceDao {
    List<Place> find(@Param("kw") String kw, @Param("type") String type);

    Place get(int id);

    Place byName(String name);

    int insert(Place p);

    int update(Place p);

    int delete(int id);

    int countByName(@Param("name") String name, @Param("id") Integer id);

    int refs(int id);
}
