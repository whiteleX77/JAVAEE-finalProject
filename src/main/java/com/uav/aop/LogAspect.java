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
            o.setUsername(user == null ? req.getParameter("username") : user.getUsername());
            o.setAction(log.value());
            o.setUri(req.getMethod() + " " + req.getRequestURI());
            o.setIp(req.getRemoteAddr());
            o.setCostMs((int) (System.currentTimeMillis() - start));
            o.setOk(error == null);
            if (error != null) {
                String m = String.valueOf(error.getMessage());
                o.setError(m.length() > 250 ? m.substring(0, 250) : m);
            }
            dao.insert(o);
        }
    }
}
