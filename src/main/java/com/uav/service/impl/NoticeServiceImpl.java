package com.uav.service.impl;

import com.uav.dao.NoticeDao;
import com.uav.dao.UserDao;
import com.uav.entity.Notice;
import com.uav.entity.User;
import com.uav.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoticeServiceImpl implements NoticeService {
    @Autowired
    private NoticeDao dao;
    @Autowired
    private UserDao userDao;

    @Override
    public void send(int userId, String text, String link) {
        Notice n = new Notice();
        n.setUserId(userId);
        n.setText(text.length() > 255 ? text.substring(0, 254) + "…" : text);
        n.setLink(link);
        dao.insert(n);
    }

    @Override
    public void toDept(String dept, String text, String link) {
        for (User u : userDao.staff(dept)) {
            send(u.getId(), text, link);
        }
    }

    @Override
    public void toAdmins(String text, String link) {
        for (User u : userDao.find(null, "ADMIN", true)) {
            send(u.getId(), text, link);
        }
    }

    @Override
    public List<Notice> mine(int userId) {
        return dao.mine(userId);
    }

    @Override
    public List<Notice> fresh(int userId, int after) {
        return dao.fresh(userId, after);
    }

    @Override
    public int lastId(int userId) {
        return dao.lastId(userId);
    }

    @Override
    public int unread(int userId) {
        return dao.unread(userId);
    }

    @Override
    public void read(int id, int userId) {
        dao.read(id, userId);
    }

    @Override
    public void seen(Integer userId, String link) {
        List<Integer> ids = dao.about(userId, link);
        if (!ids.isEmpty()) {
            dao.seen(ids);
        }
    }

    @Override
    public void readAll(int userId) {
        dao.readAll(userId);
    }
}
