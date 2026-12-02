package com.uav.dao;

import com.uav.entity.Notice;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface NoticeDao {
    List<Notice> mine(int userId);

    int unread(int userId);

    int insert(Notice n);

    int read(@Param("id") int id, @Param("userId") int userId);

    int readAll(int userId);
}
