package com.uav.sim;

import com.uav.common.Geo;
import com.uav.entity.DroneModel;
import com.uav.entity.NoFlyZone;
import com.uav.entity.Weather;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RiskEvaluatorTest {
    private final RiskEvaluator evaluator = new RiskEvaluator();
    private final List<double[]> square = List.of(new double[]{600, 300}, new double[]{800, 300},
            new double[]{800, 500}, new double[]{600, 500}, new double[]{600, 300});

    private static DroneModel model() {
        DroneModel m = new DroneModel();
        m.setName("DJI Matrice 30T");
        m.setMaxFlightMin(41);
        m.setMaxWind(12.0);
        return m;
    }

    private static Weather weather(double speed, int dir, String turbulence) {
        Weather w = new Weather();
        w.setWindSpeed(speed);
        w.setWindDir(dir);
        w.setTurbulence(turbulence);
        return w;
    }

    private Risk run(double airspeed, Weather w, List<NoFlyZone> zones, long seed) {
        return evaluator.evaluate(square, airspeed, 50, w, model(), zones, seed);
    }

    @Test
    @DisplayName("小风、远离禁飞区的航线判为可飞")
    void calmIsOk() {
        Risk r = run(8, weather(2, 45, "LIGHT"), List.of(), 1);
        assertEquals(Risk.OK, r.getVerdict());
        assertEquals(800, r.getLength(), 1e-6);
    }

    @Test
    @DisplayName("风速超过机型抗风上限判为不建议")
    void windAboveLimit() {
        Risk r = run(15, weather(13, 90, "LIGHT"), List.of(), 1);
        assertTrue(r.isRejected());
        assertTrue(r.getReasons().stream().anyMatch(s -> s.contains("抗风上限 12 m/s")));
    }

    @Test
    @DisplayName("侧风达到巡航速度时判为不建议")
    void crosswindBlocks() {
        Risk r = run(5, weather(6, 90, "LIGHT"), List.of(), 1);
        assertTrue(r.isRejected());
        assertTrue(r.getReasons().contains("有航段逆风或侧风超过巡航速度，无法保持航向"));
    }

    @Test
    @DisplayName("直线航段穿过禁飞区时判为不建议并写明禁飞区编号")
    void legThroughZone() {
        NoFlyZone z = new NoFlyZone();
        z.setCode("T-01");
        z.setCenterLng(Geo.lng(700));
        z.setCenterLat(Geo.lat(300));
        z.setRadius(30);
        Risk r = run(8, weather(2, 45, "LIGHT"), List.of(z), 1);
        assertTrue(r.isRejected());
        assertTrue(r.getReasons().get(0).contains("T-01"));
    }

    @Test
    @DisplayName("同一组输入和种子，评估结果完全相同")
    void sameSeedSameResult() {
        Weather w = weather(4, 30, "MODERATE");
        assertEquals(run(8, w, List.of(), 7).getDevP95(), run(8, w, List.of(), 7).getDevP95());
    }

    @Test
    @DisplayName("湍流越强，阵风下的偏航越大")
    void turbulenceRaisesDeviation() {
        double light = run(8, weather(3, 30, "LIGHT"), List.of(), 7).getDevP95();
        double severe = run(8, weather(3, 30, "SEVERE"), List.of(), 7).getDevP95();
        assertTrue(severe > light);
    }
}
