package com.uav.controller;

import com.uav.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.ContextHierarchy;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@WebAppConfiguration
@ContextHierarchy({
        @ContextConfiguration(locations = "classpath:applicationContext.xml"),
        @ContextConfiguration(locations = "classpath:spring-mvc.xml")
})
@Transactional
class WebLayerTest {
    @Autowired
    private WebApplicationContext wac;
    @Autowired
    private DataSource dataSource;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(wac).build();
    }

    private static MockHttpSession as(int userId) {
        User u = new User();
        u.setId(userId);
        MockHttpSession s = new MockHttpSession();
        s.setAttribute("user", u);
        return s;
    }

    private static String body(MvcResult r) throws Exception {
        return r.getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("未登录访问页面时跳到登录页")
    void pageNeedsLogin() throws Exception {
        mvc.perform(get("/missions")).andExpect(status().isFound()).andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("未登录调用接口时返回 401 的 JSON")
    void apiNeedsLogin() throws Exception {
        MvcResult r = mvc.perform(get("/api/monitor")).andExpect(status().isUnauthorized()).andReturn();
        assertTrue(body(r).contains("\"code\":401"));
    }

    @Test
    @DisplayName("操作员打开用户管理得到 403")
    void operatorForbidden() throws Exception {
        mvc.perform(get("/users").session(as(2)))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/WEB-INF/jsp/error.jsp"));
    }

    @Test
    @DisplayName("管理员可以打开用户管理")
    void adminAllowed() throws Exception {
        MvcResult r = mvc.perform(get("/users").session(as(5))).andExpect(status().isOk()).andReturn();
        assertEquals("user/list", r.getModelAndView().getViewName());
    }

    @Test
    @DisplayName("学生登录后进师生端，打不开管理端页面，值班员打不开师生端")
    void portalsSeparated() throws Exception {
        mvc.perform(get("/").session(as(10))).andExpect(redirectedUrl("/me"));
        mvc.perform(get("/me").session(as(10))).andExpect(status().isOk());
        for (String path : new String[]{"/monitor", "/orders", "/findings", "/missions", "/api/monitor"}) {
            mvc.perform(get(path).session(as(10))).andExpect(status().isForbidden());
        }
        mvc.perform(get("/me").session(as(2))).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("直接打开只能提交的地址返回 405，缺少必填项时回到表单并提示")
    void badRequests() throws Exception {
        mvc.perform(get("/missions/1/start").session(as(5))).andExpect(status().isMethodNotAllowed());
        MvcResult r = mvc.perform(post("/users/save").session(as(5)).param("username", "op99").param("realName", "张三")
                .param("role", "OPERATOR").param("pwd", "123456")).andExpect(status().isOk()).andReturn();
        assertEquals("user/form", r.getModelAndView().getViewName());
        assertEquals("值班员要选所属部门", r.getModelAndView().getModel().get("error"));
    }

    @Test
    @DisplayName("账号被停用后，已登录的会话也会被踢回登录页")
    void disabledUserKicked() throws Exception {
        new JdbcTemplate(dataSource).update("UPDATE sys_user SET enabled = 0 WHERE id = 4");
        mvc.perform(get("/monitor").session(as(4))).andExpect(status().isFound()).andExpect(redirectedUrl("/login"));
    }

    @Test
    @DisplayName("密码错误时留在登录页并提示")
    void wrongPassword() throws Exception {
        MvcResult r = mvc.perform(post("/login").param("username", "op01").param("password", "wrong"))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals("login", r.getModelAndView().getViewName());
        assertEquals("账号或密码不正确", r.getModelAndView().getModel().get("error"));
    }

    @Test
    @DisplayName("登录成功后跳到首页，会话里有当前用户")
    void loginOk() throws Exception {
        MvcResult r = mvc.perform(post("/login").param("username", "op01").param("password", "123456"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/"))
                .andReturn();
        assertNotNull(r.getRequest().getSession().getAttribute("user"));
    }

    @Test
    @DisplayName("不登录可以打开注册页，提交值班员注册时提示联系管理员")
    void registerPage() throws Exception {
        mvc.perform(get("/register")).andExpect(status().isOk());
        MvcResult r = mvc.perform(post("/register").param("role", "OPERATOR").param("username", "op77")
                        .param("realName", "张三").param("phone", "13900000000").param("pwd", "abc123").param("again", "abc123"))
                .andExpect(status().isOk()).andReturn();
        assertEquals("register", r.getModelAndView().getViewName());
        assertTrue(r.getModelAndView().getModel().get("error").toString().contains("请联系管理员"));
    }

    @Test
    @DisplayName("设备接口不带密钥返回 401，带上密钥后按业务规则检查")
    void deviceKey() throws Exception {
        mvc.perform(get("/api/device/mission").param("drone", "UAV-06")).andExpect(status().isUnauthorized());
        MvcResult r = mvc.perform(get("/api/device/mission").param("drone", "UAV-06")
                        .header("X-Device-Key", "uav-demo-key"))
                .andExpect(status().isBadRequest())
                .andReturn();
        assertTrue(body(r).contains("没有执行中的任务"));
    }
}
