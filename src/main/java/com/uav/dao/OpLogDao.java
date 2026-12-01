package com.uav.dao;

import com.uav.entity.OpLog;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

public interface OpLogDao {
    int insert(OpLog log);

    List<OpLog> find(@Param("username") String username, @Param("action") String action, @Param("ok") Boolean ok,
                     @Param("from") LocalDate from, @Param("to") LocalDate to);
}
