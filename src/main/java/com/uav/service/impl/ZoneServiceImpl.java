package com.uav.service.impl;

import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.common.Checks;
import com.uav.common.Geo;
import com.uav.common.NotFoundException;
import com.uav.dao.ZoneDao;
import com.uav.entity.NoFlyZone;
import com.uav.service.ZoneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ZoneServiceImpl implements ZoneService {
    @Autowired
    private ZoneDao dao;

    @Override
    public List<NoFlyZone> enabled() {
        return dao.enabled();
    }

    @Override
    public List<NoFlyZone> find(String kw, Boolean enabled) {
        return dao.find(kw, enabled);
    }

    @Override
    public NoFlyZone get(int id) {
        NoFlyZone z = dao.get(id);
        if (z == null) {
            throw new NotFoundException("找不到这个禁飞区");
        }
        return z;
    }

    @Override
    @Log("保存禁飞区")
    public void save(NoFlyZone z) {
        Checks.text(z.getName(), 32, "名称要填写，最多 32 个字");
        if (z.getCode() == null || !z.getCode().matches("[A-Za-z0-9-]{1,8}")) {
            throw new BizException("编号用 1 到 8 位字母、数字或短横线");
        }
        if (z.getCenterLng() == null || z.getCenterLat() == null || !Geo.onMap(z.getCenterLng(), z.getCenterLat())) {
            throw new BizException("圆心要在校园图范围内，在图上点一下即可");
        }
        if (z.getRadius() == null || z.getRadius() < 10 || z.getRadius() > 1000) {
            throw new BizException("半径要在 10 到 1000 米之间");
        }
        if (dao.countByCode(z.getCode(), z.getId()) > 0) {
            throw new BizException("编号 " + z.getCode() + " 已被使用");
        }
        if (z.getEnabled() == null) {
            z.setEnabled(false);
        }
        if (z.getId() == null) {
            dao.insert(z);
        } else {
            get(z.getId());
            dao.update(z);
        }
    }

    @Override
    @Log("删除禁飞区")
    public void delete(int id) {
        get(id);
        dao.delete(id);
    }

    @Override
    @Log("启用或停用禁飞区")
    public void toggle(int id) {
        NoFlyZone z = get(id);
        dao.setEnabled(id, !Boolean.TRUE.equals(z.getEnabled()));
    }
}
