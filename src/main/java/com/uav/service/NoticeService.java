package com.uav.service;

import com.uav.entity.Notice;

import java.util.List;

public interface NoticeService {
    void send(int userId, String text, String link);

    void toDept(String dept, String text, String link);

    List<Notice> mine(int userId);

    int unread(int userId);

    void read(int id, int userId);

    void readAll(int userId);
}
