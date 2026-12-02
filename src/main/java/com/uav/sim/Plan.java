package com.uav.sim;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uav.common.Geo;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Plan {
    public static final double DROP_WIND = 8;
    public static final double URGENT_WIND = 10.8;
    private static final ObjectMapper JSON = new ObjectMapper();

    public final List<double[]> pts = new ArrayList<>();
    public final Map<Integer, Stop> stops = new LinkedHashMap<>();
    public final List<String> notes = new ArrayList<>();

    public static class Stop {
        public final String kind;
        public final String place;
        public final boolean urgent;
        public List<double[]> detour;

        public Stop(String kind, String place, boolean urgent, List<double[]> detour) {
            this.kind = kind;
            this.place = place;
            this.urgent = urgent;
            this.detour = detour;
        }
    }

    public void go(List<double[]> leg) {
        for (double[] p : leg) {
            if (pts.isEmpty() || Math.hypot(p[0] - last()[0], p[1] - last()[1]) > 0.5) {
                pts.add(p);
            }
        }
    }

    public void stop(Stop s) {
        stops.put(pts.size() - 1, s);
    }

    public static Plan of(List<double[]> pts) {
        Plan p = new Plan();
        p.go(pts);
        return p;
    }

    public Stop drop() {
        return stops.values().stream().filter(s -> "DROP".equals(s.kind)).findFirst().orElse(null);
    }

    public double[] last() {
        return pts.get(pts.size() - 1);
    }

    public double length() {
        return length(pts);
    }

    public int hover() {
        int s = 0;
        for (Stop t : stops.values()) {
            s += switch (t.kind) {
                case "LOAD" -> Flight.LOAD;
                case "LOOK" -> Flight.LOOK;
                default -> Flight.CHECK + Flight.LOWER + (t.urgent ? 0 : Flight.WAIT / 2);
            };
        }
        return s;
    }

    public String svg() {
        return svg(pts);
    }

    public static String svg(List<double[]> pts) {
        return pts.stream().map(p -> Math.round(p[0]) + "," + Math.round(p[1])).collect(Collectors.joining(" "));
    }

    public static double length(List<double[]> pts) {
        double l = 0;
        for (int i = 0; i + 1 < pts.size(); i++) {
            l += Math.hypot(pts.get(i + 1)[0] - pts.get(i)[0], pts.get(i + 1)[1] - pts.get(i)[1]);
        }
        return l;
    }

    public String json() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("pts", lngLat());
        List<Map<String, Object>> list = new ArrayList<>();
        stops.forEach((at, s) -> {
            Map<String, Object> o = new LinkedHashMap<>();
            o.put("at", at);
            o.put("kind", s.kind);
            o.put("place", s.place);
            o.put("urgent", s.urgent);
            if (s.detour != null) {
                o.put("detour", geo(s.detour));
            }
            list.add(o);
        });
        m.put("stops", list);
        m.put("notes", notes);
        try {
            return JSON.writeValueAsString(m);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public static Plan parse(String json) {
        Plan p = new Plan();
        try {
            JsonNode root = JSON.readTree(json);
            p.pts.addAll(xy(root.get("pts")));
            for (JsonNode s : root.get("stops")) {
                JsonNode place = s.get("place");
                p.stops.put(s.get("at").asInt(), new Stop(s.get("kind").asText(),
                        place == null || place.isNull() ? null : place.asText(), s.get("urgent").asBoolean(),
                        s.has("detour") ? xy(s.get("detour")) : null));
            }
            for (JsonNode n : root.path("notes")) {
                p.notes.add(n.asText());
            }
        } catch (Exception e) {
            throw new IllegalStateException("航线数据损坏", e);
        }
        return p;
    }

    public List<double[]> lngLat() {
        return geo(pts);
    }

    private static List<double[]> geo(List<double[]> pts) {
        List<double[]> out = new ArrayList<>();
        for (double[] p : pts) {
            out.add(new double[]{Math.round(Geo.lng(p[0]) * 1e7) / 1e7, Math.round(Geo.lat(p[1]) * 1e7) / 1e7});
        }
        return out;
    }

    private static List<double[]> xy(JsonNode arr) {
        List<double[]> out = new ArrayList<>();
        for (JsonNode n : arr) {
            out.add(new double[]{Geo.x(n.get(0).asDouble()), Geo.y(n.get(1).asDouble())});
        }
        return out;
    }
}
