package com.uav.sim;

import com.uav.common.Geo;
import com.uav.entity.DroneModel;
import com.uav.entity.NoFlyZone;
import com.uav.entity.Weather;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

@Component
public class RiskEvaluator {
    public static final int SCENARIOS = 48;
    public static final double GAIN = 0.4;

    public Risk evaluate(List<double[]> path, double airspeed, double alt, Weather w, DroneModel model,
                         List<NoFlyZone> zones, long seed) {
        Risk r = new Risk();
        double[] wind = FlightPath.wind(w.getWindSpeed(), w.getWindDir());
        double[][] zs = new double[zones.size()][];
        for (int i = 0; i < zs.length; i++) {
            NoFlyZone z = zones.get(i);
            zs[i] = new double[]{Geo.x(z.getCenterLng()), Geo.y(z.getCenterLat()), z.getRadius()};
        }
        Set<String> crossed = new LinkedHashSet<>();
        boolean blocked = pass(r, path, airspeed, wind, zs, zones, crossed);
        r.setBattery(r.getSeconds() / (model.getMaxFlightMin() * 60.0) * 100);
        r.setWindSpeed(w.getWindSpeed());
        r.setMaxWind(model.getMaxWind());
        r.setSigma(Turbulence.sigma(w.getTurbulence(), alt));
        r.setScale(Turbulence.scale(alt));
        simulate(r, path, airspeed, wind, zs, seed);
        judge(r, model, crossed, blocked);
        return r;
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

    private void simulate(Risk r, List<double[]> path, double v, double[] wind, double[][] zs, long seed) {
        double rho = Math.exp(-v / r.getScale());
        double kick = r.getSigma() * Math.sqrt(1 - rho * rho);
        Random rnd = new Random(seed);
        double[] peaks = new double[SCENARIOS];
        int hits = 0;
        double marginSum = 0;
        for (int k = 0; k < SCENARIOS; k++) {
            double[] g = {r.getSigma() * rnd.nextGaussian(), r.getSigma() * rnd.nextGaussian()};
            double[] out = {0, 0, Double.MAX_VALUE};
            for (int i = 0; i + 1 < path.size(); i++) {
                leg(path.get(i), path.get(i + 1), v, wind, zs, rho, kick, rnd, g, out);
            }
            peaks[k] = out[1];
            if (out[2] < 0) {
                hits++;
            }
            marginSum += out[2];
        }
        Arrays.sort(peaks);
        r.setScenarios(SCENARIOS);
        r.setHits(hits);
        r.setDevMean(Arrays.stream(peaks).average().orElse(0));
        r.setDevP95(peaks[(int) Math.ceil(0.95 * SCENARIOS) - 1]);
        r.setMarginMean(zs.length == 0 ? null : marginSum / SCENARIOS);
    }

    private void leg(double[] p, double[] q, double v, double[] wind, double[][] zs, double rho, double kick,
                     Random rnd, double[] g, double[] out) {
        double l = Math.hypot(q[0] - p[0], q[1] - p[1]);
        double gs = l < 1e-6 ? -1 : FlightPath.groundSpeed(p, q, v, wind[0], wind[1]);
        if (gs <= 0) {
            return;
        }
        double ux = (q[0] - p[0]) / l;
        double uy = (q[1] - p[1]) / l;
        int steps = (int) Math.ceil(l / gs);
        for (int s = 1; s <= steps; s++) {
            g[0] = rho * g[0] + kick * rnd.nextGaussian();
            g[1] = rho * g[1] + kick * rnd.nextGaussian();
            out[0] += g[0] * -uy + g[1] * ux - GAIN * out[0];
            out[1] = Math.max(out[1], Math.abs(out[0]));
            double d = Math.min(s * gs, l);
            double x = p[0] + ux * d - uy * out[0];
            double y = p[1] + uy * d + ux * out[0];
            for (double[] z : zs) {
                out[2] = Math.min(out[2], Math.hypot(x - z[0], y - z[1]) - z[2]);
            }
        }
    }

    private void judge(Risk r, DroneModel model, Set<String> crossed, boolean blocked) {
        List<String> no = new ArrayList<>();
        List<String> warn = new ArrayList<>();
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
        if (crossed.isEmpty() && r.getHits() > 0) {
            String s = String.format("%d 次阵风仿真中有 %d 次偏入禁飞区", r.getScenarios(), r.getHits());
            (r.getHits() >= 0.1 * r.getScenarios() ? no : warn).add(s);
        }
        if (r.getDevP95() > 15) {
            warn.add(String.format("阵风下最大偏航的 95%% 分位为 %.1f m", r.getDevP95()));
        }
        r.getReasons().addAll(no);
        r.getReasons().addAll(warn);
        if (!no.isEmpty()) {
            r.setVerdict(Risk.NO);
        } else if (!warn.isEmpty()) {
            r.setVerdict(Risk.CAUTION);
        } else {
            r.setVerdict(Risk.OK);
            r.getReasons().add("风速、续航和禁飞区裕度都在安全范围内");
        }
    }
}
