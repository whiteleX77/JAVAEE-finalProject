package com.uav.service.impl;

import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.dao.UserDao;
import com.uav.entity.User;
import com.uav.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserDao dao;

    @Override
    @Log("登录")
    public User login(String username, String password) {
        User u = dao.findByUsername(username);
        if (u == null || !u.getPassword().equals(md5(u.getSalt() + password))) {
            throw new BizException("账号或密码不正确");
        }
        if (!Boolean.TRUE.equals(u.getEnabled())) {
            throw new BizException("账号已停用，请联系管理员");
        }
        u.setPassword(null);
        u.setSalt(null);
        return u;
    }

    static String md5(String s) {
        return DigestUtils.md5DigestAsHex(s.getBytes(StandardCharsets.UTF_8));
    }
}
