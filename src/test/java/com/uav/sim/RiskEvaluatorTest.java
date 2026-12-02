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

    private static NoFlyZone zone(double x, double y, int r) {
        NoFlyZone z = new NoFlyZone();
        z.setCode("T-01");
        z.setCenterLng(Geo.lng(x));
        z.setCenterLat(Geo.lat(y));
        z.setRadius(r);
        return z;
    }

    private Risk run(double airspeed, Weather w, List<NoFlyZone> zones) {
        return evaluator.evaluate(square, 0, airspeed, 50, w, model(), zones, 1);
    }

    @Test
    @DisplayName("小风、远离禁飞区的航线判为可飞")
    void calmIsOk() {
        Risk r = run(8, weather(2, 45, "LIGHT"), List.of());
        assertEquals(Risk.OK, r.getVerdict());
        assertEquals(800, r.getLength(), 1e-6);
    }

    @Test
    @DisplayName("风速超过机型抗风上限判为不建议")
    void windAboveLimit() {
        Risk r = run(15, weather(13, 90, "LIGHT"), List.of());
        assertTrue(r.isRejected());
        assertTrue(r.getReasons().stream().anyMatch(s -> s.contains("抗风上限 12 m/s")));
    }

    @Test
    @DisplayName("侧风达到巡航速度时判为不建议")
    void crosswindBlocks() {
        Risk r = run(5, weather(6, 90, "LIGHT"), List.of());
        assertTrue(r.isRejected());
        assertTrue(r.getReasons().contains("有航段逆风或侧风超过巡航速度，无法保持航向"));
    }

    @Test
    @DisplayName("直线航段穿过禁飞区时判为不建议并写明禁飞区编号")
    void legThroughZone() {
        Risk r = run(8, weather(2, 45, "LIGHT"), List.of(zone(700, 300, 30)));
        assertTrue(r.isRejected());
        assertTrue(r.getReasons().get(0).contains("T-01"));
    }

    @Test
    @DisplayName("悬停时间计入用时和耗电")
    void hoverCounts() {
        Weather calm = weather(0, 0, "LIGHT");
        Risk fly = run(8, calm, List.of());
        Risk stay = evaluator.evaluate(square, 120, 8, 50, calm, model(), List.of(), 1);
        assertEquals(fly.getSeconds() + 120, stay.getSeconds(), 1e-6);
        assertTrue(stay.getBattery() > fly.getBattery());
    }

    @Test
    @DisplayName("湍流越强，预计偏航越大，离禁飞区太近时从可飞变成谨慎、不建议")
    void turbulenceNeedsMoreRoom() {
        List<NoFlyZone> near = List.of(zone(700, 240, 50));
        assertEquals(Risk.OK, run(8, weather(2, 45, "LIGHT"), near).getVerdict());
        assertEquals(Risk.CAUTION, run(8, weather(2, 45, "MODERATE"), near).getVerdict());
        assertEquals(Risk.NO, run(8, weather(2, 45, "SEVERE"), near).getVerdict());
    }
}
