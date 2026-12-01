package com.uav.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.common.NotFoundException;
import com.uav.dao.DroneDao;
import com.uav.dao.MaintenanceDao;
import com.uav.entity.Drone;
import com.uav.entity.Maintenance;
import com.uav.service.MaintenanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Set;

@Service
public class MaintenanceServiceImpl implements MaintenanceService {
    private static final Set<String> AFTER = Set.of("IDLE", "MAINTAIN", "RETIRED");

    @Autowired
    private MaintenanceDao dao;
    @Autowired
    private DroneDao droneDao;

    @Override
    public PageInfo<Maintenance> page(Integer droneId, String type, int page) {
        PageHelper.startPage(page, 10);
        return new PageInfo<>(dao.find(droneId, type));
    }

    @Override
    public Maintenance get(int id) {
        Maintenance m = dao.get(id);
        if (m == null) {
            throw new NotFoundException("找不到这条维保记录");
        }
        return m;
    }

    @Override
    @Log("新增维保记录")
    @Transactional
    public void add(Maintenance m, String after, int userId) {
        Drone d = m.getDroneId() == null ? null : droneDao.get(m.getDroneId());
        if (d == null) {
            throw new BizException("请选择无人机");
        }
        if (!TYPES.contains(m.getType())) {
            throw new BizException("维保类型只能选保养、维修、换电池或固件升级");
        }
        if (!AFTER.contains(after)) {
            throw new BizException("维保后的状态只能选空闲、维护或退役");
        }
        check(m);
        m.setUserId(userId);
        dao.insert(m);
        if (droneDao.maintain(d.getId(), after, "换电池".equals(m.getType())) == 0) {
            throw new BizException(d.getCode() + " 正在执行任务，落地后再登记维保");
        }
    }

    @Override
    @Log("修改维保记录")
    public void update(Maintenance m) {
        get(m.getId());
        check(m);
        dao.update(m);
    }

    @Override
    @Log("删除维保记录")
    public void delete(int id) {
        get(id);
        dao.delete(id);
    }

    private void check(Maintenance m) {
        if (m.getContent() == null || m.getContent().isBlank() || m.getContent().length() > 255) {
            throw new BizException("维保内容要填，最多 255 个字");
        }
        if (m.getCost() == null) {
            m.setCost(BigDecimal.ZERO);
        }
        if (m.getCost().signum() < 0 || m.getCost().compareTo(new BigDecimal("999999.99")) > 0) {
            throw new BizException("费用在 0 到 999999.99 元之间");
        }
        if (m.getDoneOn() == null || m.getDoneOn().after(new Date())) {
            throw new BizException("维保日期要填，不能晚于今天");
        }
    }
}
