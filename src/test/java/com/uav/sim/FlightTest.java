package com.uav.sim;

import com.uav.entity.Drone;
import com.uav.entity.DroneModel;
import com.uav.entity.Mission;
import com.uav.entity.Weather;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightTest {
    private static Flight flight(int id, boolean urgent, boolean backup, String link) {
        Mission m = new Mission();
        m.setId(id);
        m.setCode("M" + id);
        m.setType("DELIVERY");
        m.setSpeed(10.0);
        m.setAltitude(60);
        DroneModel model = new DroneModel();
        model.setName("DJI Matrice 350 RTK");
        model.setMaxFlightMin(55);
        model.setMaxWind(12.0);
        Drone d = new Drone();
        d.setId(1);
        d.setCode("UAV-09");
        d.setLink(link);
        d.setModel(model);
        Weather w = new Weather();
        w.setWindSpeed(3.0);
        w.setWindDir(90);
        w.setTurbulence("LIGHT");
        double[] home = {1490, 330};
        double[] pickup = {1480, 330};
        double[] target = {1300, 400};
        Plan p = new Plan();
        p.go(List.of(home, pickup));
        p.stop(new Plan.Stop("LOAD", "食堂", false, null));
        p.go(List.of(target));
        p.stop(new Plan.Stop("DROP", null, urgent, backup ? List.of(target, new double[]{1300, 440}) : null));
        p.go(List.of(home));
        return new Flight(m, d, w, p);
    }

    private static void fly(Flight f) {
        for (int i = 0; i < 2000 && !f.done; i++) {
            f.step(List.of());
        }
        assertTrue(f.done);
    }

    @Test
    @DisplayName("急救物资到达后直接吊放，任务正常结束并回到起降点")
    void urgentDropsAtOnce() {
        Flight f = flight(1, true, true, "SIM");
        fly(f);
        assertEquals(List.of("DELIVERED"), f.signals);
        assertFalse(f.returning);
        assertEquals(1490, f.x, 1e-6);
        assertEquals(330, f.y, 1e-6);
    }

    @Test
    @DisplayName("普通配送要么投放要么带回，人多时会转到备用点，最后都回到起降点")
    void dropsOrBringsBack() {
        Set<String> seen = new HashSet<>();
        for (int id = 1; id <= 300; id++) {
            Flight f = flight(id, false, true, "SIM");
            fly(f);
            assertEquals(1, f.signals.size());
            assertEquals(330, f.y, 1e-6);
            seen.addAll(f.signals);
            f.marks.stream().filter(m -> m.getText().contains("到达备用投放点")).findFirst()
                    .ifPresent(m -> seen.add("BACKUP"));
        }
        assertEquals(Set.of("DELIVERED", "UNDELIVERED", "BACKUP"), seen);
    }

    @Test
    @DisplayName("电量低于 20% 时自动返航，没投放的货物带回")
    void lowBatteryReturns() {
        Flight f = flight(2, false, false, "SIM");
        for (int i = 0; i < 35; i++) {
            f.step(List.of());
        }
        f.battery = 19;
        fly(f);
        assertTrue(f.returning);
        assertEquals("低电量自动返航", f.reason);
        assertFalse(f.signals.contains("DELIVERED"));
    }

    @Test
    @DisplayName("机载设备没飞完航线就报降落时，任务按中止处理并留下事件")
    void deviceLandsEarly() {
        Flight f = flight(3, false, false, "DEVICE");
        f.report(1480, 330, 60, 8, 95, List.of());
        f.land();
        assertTrue(f.done && f.returning);
        assertEquals("航线没飞完就降落", f.marks.get(f.marks.size() - 1).getText());
    }
}
