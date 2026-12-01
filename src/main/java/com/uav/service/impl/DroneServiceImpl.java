package com.uav.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.common.NotFoundException;
import com.uav.dao.DroneDao;
import com.uav.dao.DroneModelDao;
import com.uav.entity.Drone;
import com.uav.entity.DroneModel;
import com.uav.service.DroneService;
import com.uav.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

@Service
public class DroneServiceImpl implements DroneService {
    private static final Set<String> EDITABLE = Set.of("IDLE", "MAINTAIN", "RETIRED");

    @Autowired
    private DroneDao dao;
    @Autowired
    private DroneModelDao modelDao;
    @Autowired
    private FileService files;

    @Override
    public PageInfo<Drone> page(String kw, Integer modelId, String status, int page) {
        PageHelper.startPage(page, 8);
        return new PageInfo<>(dao.find(kw, modelId, status));
    }

    @Override
    public Drone get(int id) {
        Drone d = dao.get(id);
        if (d == null) {
            throw new NotFoundException("找不到这架无人机");
        }
        return d;
    }

    @Override
    public List<Drone> all() {
        return dao.find(null, null, null);
    }

    @Override
    public List<DroneModel> models() {
        return modelDao.all();
    }

    @Override
    @Log("保存无人机")
    @Transactional
    public void save(Drone d, MultipartFile photo) {
        if (blank(d.getCode()) || blank(d.getSn()) || d.getModelId() == null
                || d.getHomeLng() == null || d.getHomeLat() == null) {
            throw new BizException("编号、序列号、机型和起降点都要填写");
        }
        if (!EDITABLE.contains(d.getStatus())) {
            throw new BizException("状态只能选空闲、维护或退役");
        }
        if (d.getLink() == null) {
            d.setLink("SIM");
        }
        if (!"SIM".equals(d.getLink()) && !d.isDevice()) {
            throw new BizException("接入方式只能选模拟器或机载设备");
        }
        if (dao.countByCode(d.getCode(), d.getId()) > 0) {
            throw new BizException("编号 " + d.getCode() + " 已被使用");
        }
        if (dao.countBySn(d.getSn(), d.getId()) > 0) {
            throw new BizException("序列号 " + d.getSn() + " 已经登记过");
        }
        if (d.getBatteryCycles() == null) {
            d.setBatteryCycles(0);
        }
        if (d.getId() != null && "FLYING".equals(get(d.getId()).getStatus())) {
            throw new BizException(d.getCode() + " 正在执行任务，任务结束后再修改");
        }
        if (photo != null && !photo.isEmpty()) {
            d.setPhoto(files.save(photo));
        }
        if (d.getId() == null) {
            dao.insert(d);
        } else {
            dao.update(d);
        }
    }

    @Override
    @Log("删除无人机")
    public void delete(int id) {
        Drone d = get(id);
        if ("FLYING".equals(d.getStatus())) {
            throw new BizException(d.getCode() + " 正在执行任务，不能删除");
        }
        try {
            dao.delete(id);
        } catch (DataIntegrityViolationException e) {
            throw new BizException(d.getCode() + " 已有任务或维保记录，不能删除，可以把状态改成退役");
        }
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
