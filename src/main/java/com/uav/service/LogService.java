package com.uav.service;

import com.github.pagehelper.PageInfo;
import com.uav.entity.OpLog;

import java.time.LocalDate;

public interface LogService {
    PageInfo<OpLog> page(String username, String action, Boolean ok, LocalDate from, LocalDate to, int page);
}
