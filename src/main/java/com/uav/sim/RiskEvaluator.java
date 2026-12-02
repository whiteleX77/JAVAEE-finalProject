package com.uav.sim;

import com.uav.common.Geo;
import com.uav.entity.DroneModel;
import com.uav.entity.NoFlyZone;
import com.uav.entity.Weather;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Component
public class RiskEvaluator {
    public Risk evaluate(List<double[]> path, int hover, double airspeed, double alt, Weather w, DroneModel model,
                         List<NoFlyZone> zones, long seed) {
        Risk r = new Risk();
        double[] wind = FlightPath.wind(w.getWindSpeed(), w.getWindDir());
        double[][] zs = PathPlanner.zones(zones);
        Set<String> crossed = new LinkedHashSet<>();
        boolean blocked = pass(r, path, airspeed, wind, zs, zones, crossed);
        r.setSeconds(r.getSeconds() + hover);
        r.setBattery(r.getSeconds() / (model.getMaxFlightMin() * 60.0) * 100);
        r.setWindSpeed(w.getWindSpeed());
        r.setMaxWind(model.getMaxWind());
        List<String> no = new ArrayList<>();
        List<String> warn = new ArrayList<>();
        limits(r, model, crossed, blocked, no, warn);
        gusts(r, path, airspeed, alt, wind, zs, w.getTurbulence(), seed, crossed.isEmpty(), no, warn);
        r.getReasons().addAll(no);
        r.getReasons().addAll(warn);
        r.setVerdict(!no.isEmpty() ? Risk.NO : !warn.isEmpty() ? Risk.CAUTION : Risk.OK);
        if (r.getReasons().isEmpty()) {
            r.getReasons().add("风速、续航和禁飞区裕度都在安全范围内");
        }
        return r;
    }

    protected void gusts(Risk r, List<double[]> path, double airspeed, double alt, double[] wind, double[][] zs,
                         String level, long seed, boolean outside, List<String> no, List<String> warn) {
        double drift = Gust.drift(level);
        r.setDrift(drift);
        double gap = Double.MAX_VALUE;
        for (int i = 0; i + 1 < path.size(); i++) {
            double[] a = path.get(i);
            double[] b = path.get(i + 1);
            for (double[] z : zs) {
                gap = Math.min(gap, Geo.segDist(z[0], z[1], a[0], a[1], b[0], b[1]) - z[2]);
            }
        }
        if (zs.length > 0) {
            r.metric("离禁飞区最近", String.format("%.1f m", Math.max(0, gap)));
        }
        if (outside && gap < drift / 2) {
            no.add(String.format("离禁飞区最近 %.0f m，不到阵风下预计偏航 %.0f m 的一半", gap, drift));
        } else if (outside && gap < drift) {
            warn.add(String.format("离禁飞区最近 %.0f m，阵风下预计偏航 %.0f m", gap, drift));
        }
        if (drift > 15) {
            warn.add(String.format("阵风下预计最大偏航 %.0f m", drift));
        }
    }

    private boolean pass(Risk r, List<double[]> path, double v, double[] wind, double[][] zs, List<NoFlyZone> zones,
                         Set<String> crossed) {
        double length = 0;
        double seconds = 0;
        boolean blocked = false;
        for (int i = 0; i + 1 < path.size(); i++) {
            double[] a = path.get(i);
            double[] b = path.get(i + 1);
            double l = Math.hypot(b[0] - a[0], b[1] - a[1]);
            if (l < 1e-6) {
                continue;
            }
            for (int k = 0; k < zs.length; k++) {
                if (Geo.segDist(zs[k][0], zs[k][1], a[0], a[1], b[0], b[1]) < zs[k][2]) {
                    crossed.add(zones.get(k).getCode());
                }
            }
            double gs = FlightPath.groundSpeed(a, b, v, wind[0], wind[1]);
            if (gs <= 0) {
                blocked = true;
                continue;
            }
            length += l;
            seconds += l / gs;
        }
        r.setLength(length);
        r.setSeconds(seconds);
        return blocked;
    }

    private void limits(Risk r, DroneModel model, Set<String> crossed, boolean blocked, List<String> no,
                        List<String> warn) {
        if (!crossed.isEmpty()) {
            no.add("直线航段穿过禁飞区 " + String.join("、", crossed) + "，换一架起降点更近的无人机或调整航线");
        }
        if (blocked) {
            no.add("有航段逆风或侧风超过巡航速度，无法保持航向");
        }
        if (r.getWindSpeed() > model.getMaxWind()) {
            no.add(String.format("风速 %.1f m/s 超过 %s 的抗风上限 %.0f m/s", r.getWindSpeed(), model.getName(),
                    model.getMaxWind()));
        } else if (r.getWindSpeed() > 0.8 * model.getMaxWind()) {
            warn.add(String.format("风速 %.1f m/s 接近抗风上限 %.0f m/s", r.getWindSpeed(), model.getMaxWind()));
        }
        if (r.getBattery() > 70) {
            no.add(String.format("预计耗电 %.0f%%，超过 70%% 的安全上限", r.getBattery()));
        } else if (r.getBattery() > 50) {
            warn.add(String.format("预计耗电 %.0f%%，返航余量偏少", r.getBattery()));
        }
    }
}
