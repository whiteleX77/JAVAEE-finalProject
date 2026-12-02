package com.uav.common;

import jakarta.servlet.http.HttpServletRequest;

import java.net.URI;

public class Referer {
    public static String local(HttpServletRequest req, String fallback) {
        try {
            URI u = URI.create(req.getHeader("Referer"));
            String ctx = req.getContextPath();
            String path = u.getRawPath();
            if (path.startsWith(ctx + "/") && !path.startsWith(ctx + "//")) {
                path = path.substring(ctx.length());
                return u.getRawQuery() == null ? path : path + "?" + u.getRawQuery();
            }
        } catch (RuntimeException ignored) {
        }
        return fallback;
    }
}
