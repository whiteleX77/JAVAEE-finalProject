package com.uav.service;

import com.uav.entity.User;

public interface UserService {
    User login(String username, String password);
}
