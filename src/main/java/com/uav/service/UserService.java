package com.uav.service;

import com.github.pagehelper.PageInfo;
import com.uav.entity.User;

public interface UserService {
    User login(String username, String password);

    User active(int id);

    PageInfo<User> page(String kw, String role, Boolean enabled, int page);

    User get(int id);

    void save(User u, String password, int me);

    void toggle(int id, int me);

    void changePassword(int id, String old, String now);
}
