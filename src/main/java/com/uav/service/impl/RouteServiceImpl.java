package com.uav.service.impl;

import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.common.Geo;
import com.uav.common.NotFoundException;
import com.uav.dao.RouteDao;
import com.uav.dao.ZoneDao;
import com.uav.entity.NoFlyZone;
import com.uav.entity.Route;
import com.uav.entity.Waypoint;
import com.uav.service.RouteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class RouteServiceImpl implements RouteService {
    public static final List<String> PURPOSES = List.of("安防巡逻", "设施巡检", "水域巡查", "活动保障");

    @Autowired
    private RouteDao dao;
    @Autowired
    private ZoneDao zoneDao;

    @Override
    public List<Route> find(String kw, String purpose) {
        return dao.find(kw, purpose);
    }

    @Override
    public List<Route> all() {
        return dao.all();
    }

    @Override
    public Route get(int id) {
        Route r = dao.get(id);
        if (r == null) {
            throw new NotFoundException("找不到这条航线");
        }
        return r;
    }

    @Override
    @Log("保存航线")
    @Transactional
    public void save(Route r, String points, int userId) {
        if (r.getName() == null || r.getName().isBlank()) {
            throw new BizException("航线名称要填写");
        }
        if (!PURPOSES.contains(r.getPurpose())) {
            throw new BizException("请选择航线用途");
        }
        if (r.getAltitude() == null || r.getAltitude() < 20 || r.getAltitude() > 120) {
            throw new BizException("飞行高度要在 20 到 120 米之间");
        }
        if (r.getSpeed() == null || r.getSpeed() < 2 || r.getSpeed() > 15) {
            throw new BizException("巡航速度要在 2 到 15 米每秒之间");
        }
        List<Waypoint> wps = parse(points);
        if (wps.size() < 2) {
            throw new BizException("至少要有两个航点");
        }
        List<String> hit = crossings(wps, zoneDao.enabled());
        if (!hit.isEmpty()) {
            throw new BizException("航线穿过禁飞区 " + String.join("、", hit) + "，请调整航点");
        }
        if (dao.countByName(r.getName(), r.getId()) > 0) {
            throw new BizException("已有同名航线：" + r.getName());
        }
        r.setLength((int) Math.round(length(wps)));
        if (r.getId() == null) {
            r.setUserId(userId);
            dao.insert(r);
        } else {
            get(r.getId());
            dao.update(r);
            dao.deleteWaypoints(r.getId());
        }
        dao.insertWaypoints(r.getId(), wps);
    }

    @Override
    @Log("删除航线")
    public void delete(int id) {
        Route r = get(id);
        try {
            dao.delete(id);
        } catch (DataIntegrityViolationException e) {
            throw new BizException("航线「" + r.getName() + "」已有任务记录，不能删除");
        }
    }

    @Override
    public List<String> crossings(List<Waypoint> points, List<NoFlyZone> zones) {
        Set<String> hit = new LinkedHashSet<>();
        for (NoFlyZone z : zones) {
            double zx = Geo.x(z.getCenterLng());
            double zy = Geo.y(z.getCenterLat());
            for (int i = 0; i + 1 < points.size(); i++) {
                Waypoint a = points.get(i);
                Waypoint b = points.get(i + 1);
                if (Geo.segDist(zx, zy, a.getX(), a.getY(), b.getX(), b.getY()) < z.getRadius()) {
                    hit.add(z.getCode());
                }
            }
        }
        return new ArrayList<>(hit);
    }

    private List<Waypoint> parse(String points) {
        List<Waypoint> list = new ArrayList<>();
        if (points == null || points.isBlank()) {
            return list;
        }
        for (String p : points.split(";")) {
            String[] xy = p.split(",");
            try {
                double lng = Double.parseDouble(xy[0].trim());
                double lat = Double.parseDouble(xy[1].trim());
                if (!Geo.onMap(lng, lat)) {
                    throw new BizException("第 " + (list.size() + 1) + " 个航点不在校园图范围内");
                }
                list.add(new Waypoint(list.size() + 1, lng, lat));
            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                throw new BizException("航点数据格式不对");
            }
        }
        return list;
    }

    private double length(List<Waypoint> wps) {
        double s = 0;
        for (int i = 0; i + 1 < wps.size(); i++) {
            s += Math.hypot(wps.get(i + 1).getX() - wps.get(i).getX(), wps.get(i + 1).getY() - wps.get(i).getY());
        }
        return s;
    }
}
