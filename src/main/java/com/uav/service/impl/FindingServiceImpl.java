package com.uav.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.common.Geo;
import com.uav.common.NotFoundException;
import com.uav.dao.FindingDao;
import com.uav.dao.MissionDao;
import com.uav.entity.Finding;
import com.uav.entity.Mission;
import com.uav.service.FileService;
import com.uav.service.FindingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Service
public class FindingServiceImpl implements FindingService {
    private static final Map<String, String[]> FLOW = Map.of(
            "start", new String[]{"NEW", "DOING"},
            "done", new String[]{"DOING", "DONE"},
            "check", new String[]{"DONE", "CHECKED"},
            "reject", new String[]{"DONE", "DOING"});

    @Autowired
    private FindingDao dao;
    @Autowired
    private MissionDao missionDao;
    @Autowired
    private FileService files;

    @Override
    public PageInfo<Finding> page(String category, String status, String dept, int page) {
        PageHelper.startPage(page, 8);
        return new PageInfo<>(dao.find(category, status, dept, null));
    }

    @Override
    public List<Finding> all(String category, String status, String dept) {
        return dao.find(category, status, dept, null);
    }

    @Override
    public List<Finding> byMission(int missionId) {
        return dao.find(null, null, null, missionId);
    }

    @Override
    public Finding get(int id) {
        Finding f = dao.get(id);
        if (f == null) {
            throw new NotFoundException("找不到这条巡检发现");
        }
        return f;
    }

    @Override
    @Log("上报巡检发现")
    public void report(Finding f, MultipartFile photo, int userId) {
        check(f);
        f.setPhoto(photo == null || photo.isEmpty() ? null : files.save(photo));
        f.setReporterId(userId);
        dao.insert(f);
    }

    @Override
    @Log("修改巡检发现")
    public void update(Finding f, MultipartFile photo) {
        Finding old = get(f.getId());
        if (!"NEW".equals(old.getStatus())) {
            throw new BizException("这条发现已经开始处理，不能再修改");
        }
        check(f);
        f.setPhoto(photo == null || photo.isEmpty() ? old.getPhoto() : files.save(photo));
        if (dao.update(f) == 0) {
            throw new BizException("这条发现已经开始处理，不能再修改");
        }
    }

    @Override
    @Log("删除巡检发现")
    public void delete(int id) {
        Finding f = get(id);
        if (dao.delete(id) == 0) {
            throw new BizException("这条发现当前是" + f.getStatusName() + "，只有待处理的可以删除");
        }
    }

    private void check(Finding f) {
        Mission m = f.getMissionId() == null ? null : missionDao.get(f.getMissionId());
        if (m == null || "PENDING".equals(m.getStatus())) {
            throw new BizException("请选择一个已经起飞过的任务");
        }
        if (!CATEGORIES.contains(f.getCategory()) || !DEPTS.contains(f.getDept())) {
            throw new BizException("请选择问题类型和责任部门");
        }
        if (f.getDescription() == null || f.getDescription().isBlank()) {
            throw new BizException("请写一句问题描述");
        }
        if (f.getLng() == null || f.getLat() == null || !Geo.onMap(f.getLng(), f.getLat())) {
            throw new BizException("请在地图上点出问题位置");
        }
        if (f.getUrgent() == null) {
            f.setUrgent(false);
        }
    }

    @Override
    @Log("流转巡检发现")
    public void move(int id, String action, String note) {
        String[] step = FLOW.get(action);
        if (step == null) {
            throw new BizException("未知操作：" + action);
        }
        Finding f = get(id);
        if (("done".equals(action) || "reject".equals(action)) && (note == null || note.isBlank())) {
            throw new BizException("请写一句说明");
        }
        if (dao.move(id, step[0], step[1], note) == 0) {
            throw new BizException("这条发现当前是" + f.getStatusName() + "，不能进行这个操作");
        }
    }
}
