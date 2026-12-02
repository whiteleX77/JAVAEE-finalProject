package com.uav.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.common.Checks;
import com.uav.common.NotFoundException;
import com.uav.dao.PlaceDao;
import com.uav.dao.UserDao;
import com.uav.entity.Place;
import com.uav.entity.User;
import com.uav.service.PlaceService;
import com.uav.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService {
    private static final Set<String> ROLES = Set.of("ADMIN", "OPERATOR", "TEACHER", "STUDENT");
    private final SecureRandom rnd = new SecureRandom();

    @Autowired
    private UserDao dao;
    @Autowired
    private PlaceDao placeDao;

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

    @Override
    public User active(int id) {
        User u = dao.get(id);
        return u != null && Boolean.TRUE.equals(u.getEnabled()) ? u : null;
    }

    @Override
    public PageInfo<User> page(String kw, String role, Boolean enabled, int page) {
        PageHelper.startPage(page, 10);
        return new PageInfo<>(dao.find(kw, role, enabled));
    }

    @Override
    public User get(int id) {
        User u = dao.get(id);
        if (u == null) {
            throw new NotFoundException("找不到这个用户");
        }
        return u;
    }

    @Override
    @Log("保存用户")
    @Transactional
    public void save(User u, String password, int me) {
        Checks.text(u.getRealName(), 32, "姓名要填，最多 32 个字");
        Checks.oneOf(ROLES, u.getRole(), "请选择角色");
        if ("OPERATOR".equals(u.getRole())) {
            Checks.oneOf(DEPTS, u.getDept(), "值班员要选所属部门");
        } else {
            u.setDept(null);
        }
        if ("TEACHER".equals(u.getRole()) || "STUDENT".equals(u.getRole())) {
            checkPlace(u.getRole(), u.getPlaceId());
        } else {
            u.setPlaceId(null);
        }
        if (Checks.blank(u.getPhone())) {
            u.setPhone(null);
        } else if (!u.getPhone().matches("1\\d{10}")) {
            throw new BizException("手机号是 1 开头的 11 位数字");
        }
        if (!Checks.blank(password) && password.length() < 6) {
            throw new BizException("密码至少 6 位");
        }
        if (u.getId() == null) {
            create(u, password);
        } else {
            modify(u, password, me);
        }
    }

    @Override
    @Log("启用或停用用户")
    @Transactional
    public void toggle(int id, int me) {
        User u = get(id);
        boolean on = !Boolean.TRUE.equals(u.getEnabled());
        if (!on && id == me) {
            throw new BizException("不能停用自己");
        }
        if (!on && u.isAdmin() && dao.countAdmins() <= 1) {
            throw new BizException("至少要保留一个启用的管理员");
        }
        dao.setEnabled(id, on);
    }

    @Override
    @Log("修改密码")
    public void changePassword(int id, String old, String now) {
        User u = dao.findByUsername(get(id).getUsername());
        if (old == null || !u.getPassword().equals(md5(u.getSalt() + old))) {
            throw new BizException("原密码不对");
        }
        if (now == null || now.length() < 6) {
            throw new BizException("新密码至少 6 位");
        }
        setPassword(id, now);
    }

    @Override
    @Log("修改默认送达地点")
    public void setPlace(int id, Integer placeId) {
        User u = get(id);
        checkPlace(u.getRole(), placeId);
        dao.setPlace(id, placeId);
    }

    private void checkPlace(String role, Integer placeId) {
        if (placeId == null) {
            return;
        }
        Place p = placeDao.get(placeId);
        if (p == null || !PlaceService.targetTypes(role).contains(p.getType())) {
            throw new BizException(("TEACHER".equals(role) ? "教师" : "学生") + "的默认送达地点只能选"
                    + String.join("、", PlaceService.targetTypes(role)));
        }
    }

    private void create(User u, String password) {
        if (u.getUsername() == null || !u.getUsername().matches("[A-Za-z0-9_]{3,32}")) {
            throw new BizException("账号用 3 到 32 位字母、数字或下划线");
        }
        if (Checks.blank(password)) {
            throw new BizException("新账号要设置初始密码");
        }
        if (dao.countByUsername(u.getUsername()) > 0) {
            throw new BizException("账号 " + u.getUsername() + " 已经存在");
        }
        u.setSalt(salt());
        u.setPassword(md5(u.getSalt() + password));
        dao.insert(u);
    }

    private void modify(User u, String password, int me) {
        User old = get(u.getId());
        if (!old.getRole().equals(u.getRole())) {
            if (u.getId() == me) {
                throw new BizException("不能修改自己的角色");
            }
            if (old.isAdmin() && Boolean.TRUE.equals(old.getEnabled()) && dao.countAdmins() <= 1) {
                throw new BizException("至少要保留一个启用的管理员");
            }
        }
        dao.update(u);
        if (!Checks.blank(password)) {
            setPassword(u.getId(), password);
        }
    }

    private void setPassword(int id, String password) {
        String salt = salt();
        dao.setPassword(id, md5(salt + password), salt);
    }

    private String salt() {
        String abc = "abcdefghijkmnpqrstuvwxyz23456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            sb.append(abc.charAt(rnd.nextInt(abc.length())));
        }
        return sb.toString();
    }

    static String md5(String s) {
        return DigestUtils.md5DigestAsHex(s.getBytes(StandardCharsets.UTF_8));
    }
}
