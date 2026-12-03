package com.uav.sim;

import com.uav.common.BizException;
import com.uav.common.Geo;
import com.uav.entity.NoFlyZone;
import com.uav.entity.Weather;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;

@Component
public class PathPlanner {
    public static final double MARGIN = 15;
    static final double CELL = 10;
    static final double NEAR = 25;
    static final double SKIN = 3;
    static final double X0 = -100;
    static final double Y0 = -100;
    static final int NX = 194;
    static final int NY = 142;

    @Autowired
    private PathRefiner refiner;

    public static double[][] zones(List<NoFlyZone> list) {
        double[][] zs = new double[list.size()][];
        for (int i = 0; i < zs.length; i++) {
            NoFlyZone z = list.get(i);
            zs[i] = new double[]{Geo.x(z.getCenterLng()), Geo.y(z.getCenterLat()), z.getRadius()};
        }
        return zs;
    }

    public Plan route(List<double[]> way, List<Plan.Stop> stops, double[][] zs, Weather w, double v, double alt,
                      boolean refine) {
        Plan p = new Plan();
        p.go(List.of(way.get(0)));
        for (int i = 1; i < way.size(); i++) {
            PathRefiner.Refined r = leg(p.last(), way.get(i), zs, w, v, alt, refine);
            p.go(r.path());
            if (r.note() != null && !p.notes.contains(r.note())) {
                p.notes.add(r.note());
            }
            Plan.Stop s = stops.get(i);
            if (s != null) {
                p.stop(s);
            }
        }
        for (Plan.Stop s : p.stops.values()) {
            if (s.detour != null) {
                s.detour = leg(s.detour.get(0), s.detour.get(1), zs, w, v, alt, false).path();
            }
        }
        return p;
    }

    private PathRefiner.Refined leg(double[] a, double[] b, double[][] zs, Weather w, double v, double alt,
                                    boolean refine) {
        List<double[]> raw = clear(a, b, zs, a, b) ? List.of(a, b) : search(a, b, zs);
        if (raw == null) {
            throw new BizException("找不到绕开禁飞区的航线");
        }
        List<double[]> path = straighten(raw, zs);
        return refine ? refiner.refine(path, zs, w, v, alt) : new PathRefiner.Refined(path, null);
    }

    public static double[] outside(double[] p, double[][] zs) {
        double[] q = p.clone();
        for (int k = 0; k < 3; k++) {
            for (double[] z : zs) {
                double d = Math.hypot(q[0] - z[0], q[1] - z[1]);
                if (d < z[2] + SKIN) {
                    double ux = d < 1e-6 ? 1 : (q[0] - z[0]) / d;
                    double uy = d < 1e-6 ? 0 : (q[1] - z[1]) / d;
                    q[0] = z[0] + ux * (z[2] + MARGIN);
                    q[1] = z[1] + uy * (z[2] + MARGIN);
                }
            }
        }
        return q;
    }

    public static boolean ok(double x, double y, double[][] zs, double[] a, double[] b) {
        for (double[] z : zs) {
            double d = Math.hypot(x - z[0], y - z[1]) - z[2];
            if (d >= MARGIN) {
                continue;
            }
            if (d < SKIN || Math.hypot(x - a[0], y - a[1]) > NEAR && Math.hypot(x - b[0], y - b[1]) > NEAR) {
                return false;
            }
        }
        return true;
    }

    public static boolean clear(double[] p, double[] q, double[][] zs, double[] a, double[] b) {
        double l = Math.hypot(q[0] - p[0], q[1] - p[1]);
        int n = Math.max(1, (int) Math.ceil(l / 2));
        for (int i = 0; i <= n; i++) {
            double t = (double) i / n;
            if (!ok(p[0] + t * (q[0] - p[0]), p[1] + t * (q[1] - p[1]), zs, a, b)) {
                return false;
            }
        }
        return true;
    }

    public static List<double[]> straighten(List<double[]> raw, double[][] zs) {
        double[] a = raw.get(0);
        double[] b = raw.get(raw.size() - 1);
        List<double[]> out = new ArrayList<>(List.of(a));
        int i = 0;
        while (i < raw.size() - 1) {
            int j = raw.size() - 1;
            while (j > i + 1 && !clear(raw.get(i), raw.get(j), zs, a, b)) {
                j--;
            }
            out.add(raw.get(j));
            i = j;
        }
        return out;
    }

    static List<double[]> search(double[] a, double[] b, double[][] zs) {
        int s = cell(a);
        int g = cell(b);
        if (s < 0 || g < 0) {
            return null;
        }
        boolean[] open = new boolean[NX * NY];
        for (int k = 0; k < open.length; k++) {
            double[] c = center(k);
            open[k] = k == s || k == g || ok(c[0], c[1], zs, a, b);
        }
        double[] cost = new double[open.length];
        Arrays.fill(cost, Double.MAX_VALUE);
        int[] from = new int[open.length];
        Arrays.fill(from, -1);
        boolean[] done = new boolean[open.length];
        PriorityQueue<double[]> q = new PriorityQueue<>(Comparator.comparingDouble(e -> e[0]));
        cost[s] = 0;
        q.add(new double[]{dist(s, b), s});
        while (!q.isEmpty()) {
            int k = (int) q.poll()[1];
            if (done[k]) {
                continue;
            }
            if (k == g) {
                break;
            }
            done[k] = true;
            for (int m : around(k, open)) {
                double c = cost[k] + (k % NX != m % NX && k / NX != m / NX ? Math.sqrt(2) : 1) * CELL;
                if (!done[m] && c < cost[m]) {
                    cost[m] = c;
                    from[m] = k;
                    q.add(new double[]{c + dist(m, b), m});
                }
            }
        }
        if (s != g && from[g] < 0) {
            return null;
        }
        LinkedList<double[]> path = new LinkedList<>();
        path.add(b);
        for (int k = s == g ? -1 : from[g]; k >= 0 && k != s; k = from[k]) {
            path.addFirst(center(k));
        }
        path.addFirst(a);
        return new ArrayList<>(path);
    }

    private static int[] around(int k, boolean[] open) {
        int[] out = new int[8];
        int n = 0;
        int i = k % NX;
        int j = k / NX;
        for (int ni = Math.max(0, i - 1); ni <= Math.min(NX - 1, i + 1); ni++) {
            for (int nj = Math.max(0, j - 1); nj <= Math.min(NY - 1, j + 1); nj++) {
                int m = nj * NX + ni;
                if (m != k && open[m] && open[j * NX + ni] && open[nj * NX + i]) {
                    out[n++] = m;
                }
            }
        }
        return Arrays.copyOf(out, n);
    }

    private static int cell(double[] p) {
        int i = (int) Math.floor((p[0] - X0) / CELL);
        int j = (int) Math.floor((p[1] - Y0) / CELL);
        return i < 0 || j < 0 || i >= NX || j >= NY ? -1 : j * NX + i;
    }

    private static double[] center(int k) {
        return new double[]{X0 + CELL * (k % NX) + CELL / 2, Y0 + CELL * (k / NX) + CELL / 2};
    }

    private static double dist(int k, double[] b) {
        double[] c = center(k);
        return Math.hypot(c[0] - b[0], c[1] - b[1]);
    }
}
