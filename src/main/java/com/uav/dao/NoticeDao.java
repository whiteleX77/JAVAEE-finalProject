package com.uav.dao;

import com.uav.entity.Notice;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface NoticeDao {
    List<Notice> mine(int userId);

    List<Notice> fresh(@Param("userId") int userId, @Param("after") int after);

    int lastId(int userId);

    int unread(int userId);

    int insert(Notice n);

    int read(@Param("id") int id, @Param("userId") int userId);

    List<Integer> about(@Param("userId") Integer userId, @Param("link") String link);

    int seen(@Param("ids") List<Integer> ids);

    int readAll(int userId);
}
