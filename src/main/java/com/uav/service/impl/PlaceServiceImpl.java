package com.uav.service.impl;

import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.common.Checks;
import com.uav.common.Geo;
import com.uav.common.NotFoundException;
import com.uav.dao.PlaceDao;
import com.uav.dao.ZoneDao;
import com.uav.entity.NoFlyZone;
import com.uav.entity.Place;
import com.uav.service.PlaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlaceServiceImpl implements PlaceService {
    static final double GAP = 12;

    @Autowired
    private PlaceDao dao;
    @Autowired
    private ZoneDao zoneDao;

    @Override
    public List<Place> list(String kw, String type) {
        return dao.find(kw, type);
    }

    @Override
    public List<Place> targets(String role) {
        List<String> types = PlaceService.targetTypes(role);
        return dao.find(null, null).stream().filter(p -> types.contains(p.getType())).toList();
    }

    @Override
    public Place get(int id) {
        Place p = dao.get(id);
        if (p == null) {
            throw new NotFoundException("找不到这个地点");
        }
        return p;
    }

    @Override
    @Log("保存地点")
    public void save(Place p) {
        Checks.text(p.getName(), 32, "地点名称要填，最多 32 个字");
        p.setName(p.getName().trim());
        Checks.oneOf(TYPES, p.getType(), "请选择地点类型");
        if (p.getLng() == null || p.getLat() == null || !Geo.onMap(p.getLng(), p.getLat())) {
            throw new BizException("请在地图上点出接驳点");
        }
        check(p.getLng(), p.getLat(), "接驳点");
        if (p.getBackupLng() == null || p.getBackupLat() == null) {
            p.setBackupLng(null);
            p.setBackupLat(null);
        } else {
            if (!Geo.onMap(p.getBackupLng(), p.getBackupLat())) {
                throw new BizException("备用接驳点不在地图范围内");
            }
            check(p.getBackupLng(), p.getBackupLat(), "备用接驳点");
            double d = Math.hypot(Geo.x(p.getBackupLng()) - Geo.x(p.getLng()), Geo.y(p.getBackupLat()) - Geo.y(p.getLat()));
            if (d < 15 || d > 120) {
                throw new BizException(String.format("备用接驳点离主接驳点 %.0f 米，要在 15 到 120 米之间", d));
            }
        }
        if (p.getNote() != null && p.getNote().isBlank()) {
            p.setNote(null);
        }
        if (dao.countByName(p.getName(), p.getId()) > 0) {
            throw new BizException("地点 " + p.getName() + " 已经存在");
        }
        if (p.getId() == null) {
            dao.insert(p);
        } else {
            get(p.getId());
            dao.update(p);
        }
    }

    @Override
    @Log("删除地点")
    public void delete(int id) {
        Place p = get(id);
        if (dao.refs(id) > 0) {
            throw new BizException(p.getName() + " 已被用户或服务单使用，不能删除");
        }
        dao.delete(id);
    }

    private void check(double lng, double lat, String what) {
        double x = Geo.x(lng);
        double y = Geo.y(lat);
        for (NoFlyZone z : zoneDao.enabled()) {
            double d = Math.hypot(x - Geo.x(z.getCenterLng()), y - Geo.y(z.getCenterLat())) - z.getRadius();
            if (d < GAP) {
                throw new BizException(String.format("%s离禁飞区 %s 只有 %.0f 米，至少要在区外 %.0f 米", what, z.getCode(),
                        Math.max(d, 0), GAP));
            }
        }
    }
}
