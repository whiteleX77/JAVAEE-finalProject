package com.uav.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.common.Checks;
import com.uav.common.NotFoundException;
import com.uav.common.Sealer;
import com.uav.dao.PlaceDao;
import com.uav.dao.UserDao;
import com.uav.entity.Place;
import com.uav.entity.User;
import com.uav.service.NoticeService;
import com.uav.service.PlaceService;
import com.uav.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService {
    private static final Set<String> ROLES = Set.of("ADMIN", "OPERATOR", "TEACHER", "STUDENT");
    private final SecureRandom rnd = new SecureRandom();

    @Autowired
    private UserDao dao;
    @Autowired
    private PlaceDao placeDao;
    @Autowired
    private NoticeService notices;
    @Autowired
    private Sealer sealer;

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
        u.setPwdSealed(null);
        return u;
    }

    @Override
    @Log("注册账号")
    @Transactional
    public void register(User u, String password, String again) {
        if (!"STUDENT".equals(u.getRole()) && !"TEACHER".equals(u.getRole())) {
            User a = contact();
            throw new BizException("值班员账号由管理员开通，请联系管理员 " + a.getRealName()
                    + (a.getPhone() == null ? "" : " " + a.getPhone()));
        }
        if (Checks.blank(u.getPhone())) {
            throw new BizException("手机号要填，送达和核实时值班员要联系你");
        }
        if (password == null || !password.equals(again)) {
            throw new BizException("两次输入的密码不一样");
        }
        check(u, password);
        u.setVerified(!u.isTeacher());
        create(u, password);
        notices.toAdmins("新注册的" + u.getRoleName() + "账号 " + u.getUsername() + "，" + u.getRealName() + " "
                + u.getPhone() + (u.isTeacher() ? "，核对身份后在用户页点“核对通过”" : "，请核对身份"), "/users?kw=" + u.getUsername());
    }

    @Override
    public User contact() {
        return dao.find(null, "ADMIN", true).get(0);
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
        check(u, password);
        if (u.getId() == null) {
            u.setVerified(true);
            create(u, password);
        } else {
            modify(u, password, me);
        }
    }

    private void check(User u, String password) {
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
    @Log("核对教师身份")
    @Transactional
    public void verify(int id) {
        if (dao.verify(id) == 0) {
            throw new BizException(get(id).getUsername() + " 不用核对");
        }
        notices.send(id, "教师身份已核对，可以申请教学资料、实验耗材、急救包和 AED 了", "/me");
    }

    @Override
    @Log("删除用户")
    @Transactional
    public boolean delete(int id, int me) {
        User u = get(id);
        if (id == me) {
            throw new BizException("不能删除自己");
        }
        if (u.isAdmin() && Boolean.TRUE.equals(u.getEnabled()) && dao.countAdmins() <= 1) {
            throw new BizException("至少要保留一个启用的管理员");
        }
        if (dao.countOpen(id) > 0) {
            throw new BizException(u.getUsername() + " 还有没完成的服务单或没核实的上报，处理完再删除，或者先停用");
        }
        try {
            dao.delete(id);
            return true;
        } catch (DataIntegrityViolationException e) {
            dao.retire(id);
            return false;
        }
    }

    @Override
    @Log("查看账号密码")
    public Map<Integer, String> passwords(List<User> list) {
        Map<Integer, String> map = new HashMap<>();
        for (User u : list) {
            if (!u.isAdmin()) {
                map.put(u.getId(), sealer.open(dao.sealed(u.getId())));
            }
        }
        return map;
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
        u.setPwdSealed(sealer.seal(password));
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
        dao.setPassword(id, md5(salt + password), salt, sealer.seal(password));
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
