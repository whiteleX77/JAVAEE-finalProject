package com.uav.common;

import java.util.Collection;

public class Checks {
    public static boolean blank(String s) {
        return s == null || s.isBlank();
    }

    public static void oneOf(Collection<String> allowed, String s, String msg) {
        if (s == null || !allowed.contains(s)) {
            throw new BizException(msg);
        }
    }

    public static void text(String s, int max, String msg) {
        if (blank(s) || s.length() > max) {
            throw new BizException(msg);
        }
    }
}
