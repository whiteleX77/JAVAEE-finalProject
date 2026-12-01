package com.uav.sim;

import com.uav.common.Geo;
import com.uav.entity.Alert;
import com.uav.entity.Drone;
import com.uav.entity.Mission;
import com.uav.entity.NoFlyZone;
import com.uav.entity.Route;
import com.uav.entity.Weather;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Flight {
    final int missionId;
    final String code;
    final int droneId;
    final String droneCode;
    final String modelName;
    final int routeId;
    final String routeName;
    final double airspeed;
    final double alt;
    final double drain;
    final double[] home;
    final double[] wind;
    final double rho;
    final double kick;
    final double total;
    final Random rnd;
    final Set<String> armed = new HashSet<>();
    final List<Alert> events = new ArrayList<>();

    List<double[]> path;
    int seg;
    double along;
    double covered;
    double e;
    double gx;
    double gy;
    double battery = 100;
    double distance;
    int seconds;
    double x;
    double y;
    double heading;
    double speed;
    double bias;
    int biasLeft;
    boolean returning;
    boolean done;
    String reason;

    Flight(Mission m, Route r, Drone d, Weather w, List<double[]> path) {
        missionId = m.getId();
        code = m.getCode();
        droneId = d.getId();
        droneCode = d.getCode();
        modelName = d.getModel().getName();
        routeId = r.getId();
        routeName = r.getName();
        airspeed = r.getSpeed();
        alt = r.getAltitude();
        drain = 100.0 / (d.getModel().getMaxFlightMin() * 60);
        this.path = path;
        home = path.get(0).clone();
        wind = FlightPath.wind(w.getWindSpeed(), w.getWindDir());
        double sigma = Turbulence.sigma(w.getTurbulence(), alt);
        rho = Math.exp(-airspeed / Turbulence.scale(alt));
        kick = sigma * Math.sqrt(1 - rho * rho);
        rnd = new Random(missionId * 7919L);
        gx = sigma * rnd.nextGaussian();
        gy = sigma * rnd.nextGaussian();
        double t = 0;
        for (int i = 0; i + 1 < path.size(); i++) {
            t += Math.hypot(path.get(i + 1)[0] - path.get(i)[0], path.get(i + 1)[1] - path.get(i)[1]);
        }
        total = t;
        x = home[0];
        y = home[1];
        if (w.getWindSpeed() > 0.8 * d.getModel().getMaxWind()) {
            raise("WIND", "WIND", "WARN", String.format("起飞时风速 %.1f m/s，接近抗风上限", w.getWindSpeed()));
        }
    }

    void step(List<NoFlyZone> zones) {
        if (done) {
            return;
        }
        double[] p = path.get(seg);
        double[] q = path.get(seg + 1);
        double l = Math.hypot(q[0] - p[0], q[1] - p[1]);
        double gs = l < 1e-6 ? airspeed : Math.max(0.5, FlightPath.groundSpeed(p, q, airspeed, wind[0], wind[1]));
        gx = rho * gx + kick * rnd.nextGaussian();
        gy = rho * gy + kick * rnd.nextGaussian();
        double ux = l < 1e-6 ? 0 : (q[0] - p[0]) / l;
        double uy = l < 1e-6 ? 0 : (q[1] - p[1]) / l;
        double push = gx * -uy + gy * ux + (biasLeft-- > 0 ? bias : 0);
        e += push - RiskEvaluator.GAIN * e;
        along += gs;
        distance += gs;
        covered += returning ? 0 : gs;
        seconds++;
        battery -= drain;
        speed = gs;
        if (along >= l) {
            along -= l;
            seg++;
            if (seg >= path.size() - 1) {
                x = q[0];
                y = q[1];
                done = true;
                return;
            }
            p = q;
            q = path.get(seg + 1);
            l = Math.hypot(q[0] - p[0], q[1] - p[1]);
            ux = l < 1e-6 ? 0 : (q[0] - p[0]) / l;
            uy = l < 1e-6 ? 0 : (q[1] - p[1]) / l;
            along = Math.min(along, l);
        }
        x = p[0] + ux * along - uy * e;
        y = p[1] + uy * along + ux * e;
        heading = (Math.toDegrees(Math.atan2(ux, -uy)) + 360) % 360;
        check(zones);
        if (battery < 1) {
            done = true;
            returning = true;
            reason = "电量耗尽";
        }
    }

    void recall(String why) {
        if (returning || done) {
            return;
        }
        returning = true;
        reason = why;
        path = new ArrayList<>(List.of(new double[]{x, y}, home));
        seg = 0;
        along = 0;
        e = 0;
    }

    void push(double mps, int secs) {
        bias = mps;
        biasLeft = secs;
    }

    double side(double cx, double cy) {
        double[] p = path.get(seg);
        double[] q = path.get(Math.min(seg + 1, path.size() - 1));
        double l = Math.max(1e-6, Math.hypot(q[0] - p[0], q[1] - p[1]));
        double nx = -(q[1] - p[1]) / l;
        double ny = (q[0] - p[0]) / l;
        return (cx - x) * nx + (cy - y) * ny;
    }

    FlightView view() {
        int progress = (int) Math.min(100, Math.round(covered / Math.max(1, total) * 100));
        return new FlightView(missionId, code, droneCode, modelName, routeId, routeName, round(x), round(y),
                alt, round(speed), round(battery), round(Math.abs(e)), progress, Math.round(heading),
                returning ? "返航中" : "巡检中", round(home[0]), round(home[1]), seconds);
    }

    private void check(List<NoFlyZone> zones) {
        double dev = Math.abs(e);
        if (dev > 25) {
            raise("DEV2", "DEVIATION", "DANGER", String.format("偏离航线 %.0f m", dev));
        } else if (dev > 15) {
            raise("DEV1", "DEVIATION", "WARN", String.format("偏离航线 %.0f m", dev));
        } else if (dev < 8) {
            armed.remove("DEV1");
            armed.remove("DEV2");
        }
        for (NoFlyZone z : zones) {
            double d = Math.hypot(x - Geo.x(z.getCenterLng()), y - Geo.y(z.getCenterLat())) - z.getRadius();
            if (d < 0) {
                raise("NF" + z.getCode(), "NO_FLY", "DANGER", "进入禁飞区 " + z.getCode() + " " + z.getName());
            } else if (d > 10) {
                armed.remove("NF" + z.getCode());
            }
        }
        if (battery < 20) {
            raise("BAT2", "LOW_BATTERY", "DANGER", String.format("电量 %.0f%%，自动返航", battery));
            recall("低电量自动返航");
        } else if (battery < 30) {
            raise("BAT1", "LOW_BATTERY", "WARN", String.format("电量 %.0f%%", battery));
        }
    }

    private void raise(String key, String type, String level, String message) {
        if (!armed.add(key)) {
            return;
        }
        Alert a = new Alert();
        a.setMissionId(missionId);
        a.setDroneId(droneId);
        a.setType(type);
        a.setLevel(level);
        a.setMessage(droneCode + " " + message);
        a.setLng(Geo.lng(x));
        a.setLat(Geo.lat(y));
        events.add(a);
    }

    private static double round(double v) {
        return Math.round(v * 10) / 10.0;
    }
}
