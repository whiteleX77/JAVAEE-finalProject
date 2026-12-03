package com.uav.common;

import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToIntFunction;

@Component
public class Codes {
    private final Map<String, Integer> last = new ConcurrentHashMap<>();

    public String next(String kind, ToIntFunction<String> stored) {
        String prefix = kind + new SimpleDateFormat("yyyyMMdd").format(new Date());
        int n = last.merge(prefix, stored.applyAsInt(prefix) + 1, (a, b) -> Math.max(a + 1, b));
        return prefix + String.format("%03d", n);
    }
}
