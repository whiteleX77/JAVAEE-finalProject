package com.uav.interceptor;

import com.uav.entity.User;
import com.uav.service.NoticeService;
import com.uav.service.TodoService;
import com.uav.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

public class LoginInterceptor implements HandlerInterceptor {
    private static final Set<String> OPEN = Set.of("/", "/password", "/logout", "/notices", "/notices/poll",
            "/notices/read");

    @Autowired
    private UserService users;
    @Autowired
    private NoticeService notices;
    @Autowired
    private TodoService todos;

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) throws Exception {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute("user");
        if (user != null) {
            user = users.active(user.getId());
            if (user == null) {
                session.invalidate();
            } else {
                session.setAttribute("user", user);
            }
        }
        if (user == null) {
            deny(req, resp, 401, "登录已过期，请重新登录");
            return false;
        }
        String path = req.getRequestURI().substring(req.getContextPath().length());
        boolean mine = path.equals("/me") || path.startsWith("/me/");
        if (!user.isStaff() && !mine && !OPEN.contains(path) && !path.startsWith("/upload/")) {
            deny(req, resp, 403, "师生账号请使用“我的服务”页面");
            return false;
        }
        if (user.isStaff() && mine) {
            deny(req, resp, 403, "这是师生端页面，管理端请用顶部导航");
            return false;
        }
        if (!isAjax(req)) {
            if ("GET".equals(req.getMethod()) && path.matches(".+/[0-9]+")) {
                notices.seen(user.getId(), path);
            }
            req.setAttribute("unread", notices.unread(user.getId()));
            if (user.isStaff()) {
                req.setAttribute("todoOrders", todos.countOrders(user));
                req.setAttribute("todoReports", todos.countReports(user));
            }
        }
        if (handler instanceof HandlerMethod hm && !user.isAdmin()
                && (hm.hasMethodAnnotation(Admin.class) || hm.getBeanType().isAnnotationPresent(Admin.class))) {
            deny(req, resp, 403, "只有管理员可以进行这项操作");
            return false;
        }
        return true;
    }

    private void deny(HttpServletRequest req, HttpServletResponse resp, int status, String msg) throws Exception {
        if (isAjax(req)) {
            resp.setStatus(status);
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write("{\"code\":" + status + ",\"msg\":\"" + msg + "\"}");
        } else if (status == 401) {
            resp.sendRedirect(req.getContextPath() + "/login");
        } else {
            resp.setStatus(status);
            req.setAttribute("status", status);
            req.setAttribute("msg", msg);
            req.getRequestDispatcher("/WEB-INF/jsp/error.jsp").forward(req, resp);
        }
    }

    public static boolean isAjax(HttpServletRequest req) {
        String accept = req.getHeader("Accept");
        return "XMLHttpRequest".equals(req.getHeader("X-Requested-With"))
                || (accept != null && accept.startsWith("application/json"))
                || req.getRequestURI().startsWith(req.getContextPath() + "/api/");
    }
}
