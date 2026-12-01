package com.uav.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.uav.dao.OpLogDao;
import com.uav.entity.OpLog;
import com.uav.service.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class LogServiceImpl implements LogService {
    @Autowired
    private OpLogDao dao;

    @Override
    public PageInfo<OpLog> page(String username, String action, Boolean ok, LocalDate from, LocalDate to, int page) {
        PageHelper.startPage(page, 15);
        return new PageInfo<>(dao.find(username, action, ok, from, to));
    }
}
