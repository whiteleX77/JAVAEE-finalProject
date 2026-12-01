package com.uav.dao;

import com.uav.entity.NoFlyZone;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ZoneDao {
    List<NoFlyZone> enabled();

    List<NoFlyZone> find(@Param("kw") String kw, @Param("enabled") Boolean enabled);

    NoFlyZone get(int id);

    int insert(NoFlyZone z);

    int update(NoFlyZone z);

    int delete(int id);

    int setEnabled(@Param("id") int id, @Param("enabled") boolean enabled);

    int countByCode(@Param("code") String code, @Param("id") Integer id);
}
