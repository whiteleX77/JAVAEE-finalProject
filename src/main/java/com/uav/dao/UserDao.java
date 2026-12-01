package com.uav.dao;

import com.uav.entity.User;

public interface UserDao {
    User findByUsername(String username);
}
