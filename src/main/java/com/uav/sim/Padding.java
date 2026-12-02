package com.uav.sim;

import com.uav.entity.Weather;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class Padding implements PathRefiner {
    static final double PAD = 10;

    @Override
    public Refined refine(List<double[]> path, double[][] zones, Weather w, double airspeed, double alt) {
        List<double[]> out = new ArrayList<>(path);
        double[] a = path.get(0);
        double[] b = path.get(path.size() - 1);
        boolean moved = false;
        for (int i = 1; i + 1 < out.size(); i++) {
            double[] p = out.get(i);
            double[] near = null;
            double gap = Double.MAX_VALUE;
            for (double[] z : zones) {
                double d = Math.hypot(p[0] - z[0], p[1] - z[1]) - z[2];
                if (d < gap) {
                    gap = d;
                    near = z;
                }
            }
            double push = Math.min(PAD, PathPlanner.MARGIN + PAD - gap);
            if (near == null || push <= 0) {
                continue;
            }
            double d = Math.hypot(p[0] - near[0], p[1] - near[1]);
            double[] q = {p[0] + (p[0] - near[0]) / d * push, p[1] + (p[1] - near[1]) / d * push};
            if (PathPlanner.clear(out.get(i - 1), q, zones, a, b) && PathPlanner.clear(q, out.get(i + 1), zones, a, b)) {
                out.set(i, q);
                moved = true;
            }
        }
        return new Refined(out, moved ? "拐点向外推，离禁飞区远一些" : null);
    }
}
