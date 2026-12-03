package com.uav.common;

import com.uav.interceptor.LoginInterceptor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.servlet.view.json.MappingJackson2JsonView;

import java.util.logging.Level;
import java.util.logging.Logger;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = Logger.getLogger(GlobalExceptionHandler.class.getName());

    @ExceptionHandler(BizException.class)
    public ModelAndView biz(BizException e, HttpServletRequest req, HttpServletResponse resp) {
        return reply(req, resp, e instanceof NotFoundException ? 404 : 400, e.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ModelAndView tooBig(HttpServletRequest req, HttpServletResponse resp) {
        return reply(req, resp, 400, "图片不能超过 5 MB");
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class, BindException.class})
    public ModelAndView badRequest(HttpServletRequest req, HttpServletResponse resp) {
        return reply(req, resp, 400, "请求参数缺失或格式不对");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ModelAndView conflict(DataIntegrityViolationException e, HttpServletRequest req,
                                 HttpServletResponse resp) {
        log.log(Level.WARNING, req.getRequestURI(), e);
        return reply(req, resp, 400, "有内容太长，或和已有数据冲突，请检查后重试");
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ModelAndView busy(HttpServletRequest req, HttpServletResponse resp) {
        return reply(req, resp, 409, "刚好有别人在操作同一条数据，请重试");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ModelAndView badMethod(HttpServletRequest req, HttpServletResponse resp) {
        return reply(req, resp, 405, "这个地址不能直接打开，请从页面上的按钮操作");
    }

    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public ModelAndView notFound(HttpServletRequest req, HttpServletResponse resp) {
        return reply(req, resp, 404, "没有这个页面");
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView other(Exception e, HttpServletRequest req, HttpServletResponse resp) {
        log.log(Level.SEVERE, req.getRequestURI(), e);
        return reply(req, resp, 500, "服务器出错：" + e.getClass().getSimpleName());
    }

    private ModelAndView reply(HttpServletRequest req, HttpServletResponse resp, int status, String msg) {
        resp.setStatus(status);
        if (LoginInterceptor.isAjax(req)) {
            ModelAndView mv = new ModelAndView(new MappingJackson2JsonView());
            mv.addObject("code", status);
            mv.addObject("msg", msg);
            return mv;
        }
        ModelAndView mv = new ModelAndView("error");
        mv.addObject("status", status);
        mv.addObject("msg", msg);
        return mv;
    }
}
