package com.uav.sim;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PathPlannerTest {
    private final double[] a = {400, 400};
    private final double[] b = {1000, 400};

    private static double gap(List<double[]> path, double[] z) {
        double min = Double.MAX_VALUE;
        for (int i = 0; i + 1 < path.size(); i++) {
            for (int k = 0; k <= 200; k++) {
                double x = path.get(i)[0] + (path.get(i + 1)[0] - path.get(i)[0]) * k / 200;
                double y = path.get(i)[1] + (path.get(i + 1)[1] - path.get(i)[1]) * k / 200;
                min = Math.min(min, Math.hypot(x - z[0], y - z[1]) - z[2]);
            }
        }
        return min;
    }

    @Test
    @DisplayName("直线穿过禁飞区时绕行，离禁飞区边界至少 15 米，绕行长度不超过直线的 1.2 倍")
    void goesAround() {
        double[][] zs = {{700, 400, 60}};
        assertFalse(PathPlanner.clear(a, b, zs, a, b));
        List<double[]> path = PathPlanner.straighten(PathPlanner.search(a, b, zs), zs);
        assertArrayEquals(a, path.get(0));
        assertArrayEquals(b, path.get(path.size() - 1));
        assertTrue(gap(path, zs[0]) >= PathPlanner.MARGIN - 0.5);
        assertTrue(Plan.length(path) < 1.2 * 600);
    }

    @Test
    @DisplayName("没有禁飞区挡着时，拉直后就是一条直线")
    void straightWhenFree() {
        double[][] zs = {{700, 900, 60}};
        assertEquals(2, PathPlanner.straighten(PathPlanner.search(a, b, zs), zs).size());
    }

    @Test
    @DisplayName("终点被禁飞区完全围住时找不到航线")
    void noWay() {
        double[][] zs = new double[24][];
        for (int i = 0; i < zs.length; i++) {
            double t = 2 * Math.PI * i / zs.length;
            zs[i] = new double[]{b[0] + 120 * Math.cos(t), b[1] + 120 * Math.sin(t), 30};
        }
        assertNull(PathPlanner.search(a, b, zs));
    }

    @Test
    @DisplayName("落在禁飞区里的点被推到区外 15 米处")
    void pushedOutside() {
        double[] p = PathPlanner.outside(new double[]{720, 400}, new double[][]{{700, 400, 60}});
        assertEquals(60 + PathPlanner.MARGIN, Math.hypot(p[0] - 700, p[1] - 400), 1e-6);
    }
}
