package com.uav.service.impl;

import com.uav.dao.StatDao;
import com.uav.entity.Alert;
import com.uav.entity.Weather;
import com.uav.service.StatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatServiceImpl implements StatService {
    private static final List<String> LEVELS = List.of("LIGHT", "MODERATE", "SEVERE");
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("MM-dd");

    @Autowired
    private StatDao dao;

    @Override
    public Map<String, Object> summary(int days) {
        LocalDate today = LocalDate.now();
        LocalDate since = today.minusDays(days - 1);
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("since", since.toString());
        s.put("kpi", kpi(dao.kpi(since)));
        s.put("daily", daily(since, today));
        s.put("drones", dao.droneMinutes(since));
        s.put("routes", dao.routeFlights(since));
        List<Map<String, Object>> alerts = dao.alertTypes(since);
        alerts.forEach(a -> a.put("name", Alert.typeName((String) a.get("type"))));
        s.put("alerts", alerts);
        s.put("turbulence", turbulence(since));
        s.put("findings", dao.findingCategories(since));
        s.put("depts", dao.deptHours(since));
        s.put("orders", dao.orders(since));
        return s;
    }

    private Map<String, Object> kpi(Map<String, Object> k) {
        long flights = num(k, "flights");
        k.put("rate", flights == 0 ? null : Math.round(num(k, "done") * 1000.0 / flights) / 10.0);
        k.put("km", Math.round(num(k, "meters") / 100.0) / 10.0);
        k.put("hours", Math.round(num(k, "seconds") / 360.0) / 10.0);
        return k;
    }

    private List<Map<String, Object>> daily(LocalDate since, LocalDate today) {
        Map<String, Map<String, Object>> rows = new HashMap<>();
        dao.daily(since).forEach(r -> rows.put((String) r.get("day"), r));
        List<Map<String, Object>> out = new ArrayList<>();
        for (LocalDate d = since; !d.isAfter(today); d = d.plusDays(1)) {
            Map<String, Object> r = rows.getOrDefault(d.toString(), Map.of());
            out.add(Map.of("day", d.format(DAY), "done", num(r, "done"), "aborted", num(r, "aborted")));
        }
        return out;
    }

    private List<Map<String, Object>> turbulence(LocalDate since) {
        Map<String, Map<String, Object>> rows = new HashMap<>();
        dao.turbulence(since).forEach(r -> rows.put((String) r.get("level"), r));
        List<Map<String, Object>> out = new ArrayList<>();
        for (String level : LEVELS) {
            Map<String, Object> r = rows.getOrDefault(level, Map.of());
            long flights = num(r, "flights");
            long alerts = num(r, "alerts");
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("name", Weather.turbulenceName(level));
            m.put("flights", flights);
            m.put("alerts", alerts);
            m.put("rate", flights == 0 ? null : Math.round(alerts * 100.0 / flights) / 100.0);
            out.add(m);
        }
        return out;
    }

    private static long num(Map<String, Object> m, String key) {
        Object v = m.get(key);
        return v == null ? 0 : ((Number) v).longValue();
    }
}
