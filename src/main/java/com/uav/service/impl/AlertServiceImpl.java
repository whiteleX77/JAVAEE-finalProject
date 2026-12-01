package com.uav.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.dao.AlertDao;
import com.uav.entity.Alert;
import com.uav.service.AlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertServiceImpl implements AlertService {
    @Autowired
    private AlertDao dao;

    @Override
    public PageInfo<Alert> page(String type, String level, String status, int page) {
        PageHelper.startPage(page, 12);
        return new PageInfo<>(dao.find(type, level, status, null));
    }

    @Override
    public List<Alert> byMission(int missionId) {
        return dao.find(null, null, null, missionId);
    }

    @Override
    public List<Alert> open(int limit) {
        return dao.open(limit);
    }

    @Override
    public int countOpen() {
        return dao.countOpen();
    }

    @Override
    @Log("处理告警")
    public void close(int id, int userId, String note) {
        if (note == null || note.isBlank()) {
            throw new BizException("请写一句处理说明");
        }
        if (dao.close(id, userId, note.trim()) == 0) {
            throw new BizException("这条告警已经处理过了");
        }
    }
}
