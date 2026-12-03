package com.uav.service;

import com.uav.common.BizException;
import com.uav.entity.ServiceOrder;
import com.uav.entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringJUnitConfig(locations = "classpath:applicationContext.xml")
@Transactional
class UserServiceTest {
    private static final int ADMIN = 1;
    private static final int TEACHER = 8;

    @Autowired
    private UserService users;
    @Autowired
    private NoticeService notices;
    @Autowired
    private OrderService orders;
    @Autowired
    private DataSource dataSource;

    private static User draft(String role, String name) {
        User u = new User();
        u.setRole(role);
        u.setUsername(name);
        u.setRealName("张三");
        u.setPhone("13900000000");
        return u;
    }

    @Test
    @DisplayName("学生和教师可以注册，注册后能登录，管理员收到通知")
    void registerStudentAndTeacher() {
        int before = notices.unread(ADMIN);
        users.register(draft("STUDENT", "zhangsan"), "abc123", "abc123");
        users.register(draft("TEACHER", "lisi"), "abc123", "abc123");
        assertEquals("STUDENT", users.login("zhangsan", "abc123").getRole());
        assertEquals("TEACHER", users.login("lisi", "abc123").getRole());
        assertEquals(before + 2, notices.unread(ADMIN));
    }

    @Test
    @DisplayName("自己注册的教师核对前不能申请 AED，管理员核对后开放并通知本人")
    void teacherNeedsCheck() {
        users.register(draft("TEACHER", "lisi"), "abc123", "abc123");
        User u = users.login("lisi", "abc123");
        assertTrue(u.isPending());
        assertFalse(orders.catalog(u).stream().anyMatch(i -> "AED".equals(i.category())));
        ServiceOrder o = new ServiceOrder();
        o.setCategory("AED");
        assertTrue(assertThrows(BizException.class, () -> orders.submit(o, u)).getMessage().contains("还没核对"));
        users.verify(u.getId());
        User now = users.get(u.getId());
        assertFalse(now.isPending());
        assertTrue(orders.catalog(now).stream().anyMatch(i -> "AED".equals(i.category())));
        assertEquals(1, notices.unread(u.getId()));
        assertThrows(BizException.class, () -> users.verify(u.getId()));
    }

    @Test
    @DisplayName("注册值班员或管理员时提示联系管理员")
    void staffNotOpen() {
        for (String role : List.of("OPERATOR", "ADMIN")) {
            BizException e = assertThrows(BizException.class,
                    () -> users.register(draft(role, "boss"), "abc123", "abc123"));
            assertTrue(e.getMessage().contains("请联系管理员"), e.getMessage());
        }
    }

    @Test
    @DisplayName("账号重复、两次密码不一样、没填手机都不能注册")
    void badRegister() {
        assertThrows(BizException.class, () -> users.register(draft("STUDENT", "s01"), "abc123", "abc123"));
        assertThrows(BizException.class, () -> users.register(draft("STUDENT", "zhangsan"), "abc123", "abc124"));
        User u = draft("STUDENT", "zhangsan");
        u.setPhone("");
        assertThrows(BizException.class, () -> users.register(u, "abc123", "abc123"));
    }

    @Test
    @DisplayName("管理员能看师生和值班员的密码，看不到管理员的；库里存的不是明文")
    void seePasswords() {
        users.register(draft("STUDENT", "zhangsan"), "abc123", "abc123");
        List<User> list = users.page("zhangsan", null, null, 1).getList();
        assertEquals("abc123", users.passwords(list).get(list.get(0).getId()));
        assertEquals("123456", users.passwords(List.of(users.get(TEACHER))).get(TEACHER));
        assertNull(users.passwords(List.of(users.get(ADMIN))).get(ADMIN));
        String stored = new JdbcTemplate(dataSource).queryForObject(
                "SELECT CONCAT(password, pwd_sealed) FROM sys_user WHERE username = 'zhangsan'", String.class);
        assertFalse(stored.contains("abc123"));
    }

    @Test
    @DisplayName("没有单据的账号直接删除，有单据的删除后不能登录、从列表消失，姓名还在历史单据里")
    void deleteUser() {
        users.register(draft("STUDENT", "zhangsan"), "abc123", "abc123");
        int fresh = users.page("zhangsan", null, null, 1).getList().get(0).getId();
        assertTrue(users.delete(fresh, ADMIN));
        assertFalse(users.delete(TEACHER, ADMIN));
        assertThrows(BizException.class, () -> users.login("t02", "123456"));
        assertEquals(0, users.page("t02", null, null, 1).getTotal());
        assertNull(users.active(TEACHER));
        assertNotEquals(0, new JdbcTemplate(dataSource).queryForObject(
                "SELECT COUNT(*) FROM service_order o JOIN sys_user u ON o.user_id = u.id WHERE u.real_name = '吴佳宁'",
                Integer.class));
    }

    @Test
    @DisplayName("不能删除自己，还有没完成的服务单时也不能删除")
    void deleteRefused() {
        assertThrows(BizException.class, () -> users.delete(ADMIN, ADMIN));
        assertThrows(BizException.class, () -> users.delete(11, ADMIN));
    }
}
