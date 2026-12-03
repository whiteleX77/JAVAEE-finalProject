package com.uav.service;

import com.uav.entity.Notice;

import java.util.List;

public interface NoticeService {
    void send(int userId, String text, String link);

    void toDept(String dept, String text, String link);

    void toAdmins(String text, String link);

    List<Notice> mine(int userId);

    List<Notice> fresh(int userId, int after);

    int lastId(int userId);

    int unread(int userId);

    void read(int id, int userId);

    void seen(Integer userId, String link);

    void readAll(int userId);
}
