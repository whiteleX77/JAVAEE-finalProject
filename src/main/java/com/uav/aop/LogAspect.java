package com.uav.aop;

import com.uav.dao.OpLogDao;
import com.uav.entity.OpLog;
import com.uav.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Order(1)
@Component
public class LogAspect {
    @Autowired
    private OpLogDao dao;

    @Around("@annotation(log)")
    public Object around(ProceedingJoinPoint pjp, Log log) throws Throwable {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs)) {
            return pjp.proceed();
        }
        HttpServletRequest req = attrs.getRequest();
        long start = System.currentTimeMillis();
        Throwable error = null;
        try {
            return pjp.proceed();
        } catch (Throwable e) {
            error = e;
            throw e;
        } finally {
            HttpSession session = req.getSession(false);
            User user = session == null ? null : (User) session.getAttribute("user");
            OpLog o = new OpLog();
            o.setUserId(user == null ? null : user.getId());
            o.setUsername(cut(user == null ? name(req) : user.getUsername(), 32));
            o.setAction(log.value());
            o.setUri(cut(req.getMethod() + " " + req.getRequestURI(), 128));
            o.setIp(req.getRemoteAddr());
            o.setCostMs((int) (System.currentTimeMillis() - start));
            o.setOk(error == null);
            if (error != null) {
                o.setError(cut(String.valueOf(error.getMessage()), 255));
            }
            dao.insert(o);
        }
    }

    private static String name(HttpServletRequest req) {
        String s = req.getParameter("username");
        return s == null ? null : s.trim();
    }

    private static String cut(String s, int max) {
        return s == null || s.length() <= max ? s : s.substring(0, max);
    }
}
