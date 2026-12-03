package com.uav.sim;

import com.uav.common.Geo;
import com.uav.entity.Alert;
import com.uav.entity.Drone;
import com.uav.entity.FlightEvent;
import com.uav.entity.Mission;
import com.uav.entity.NoFlyZone;
import com.uav.entity.Telemetry;
import com.uav.entity.Weather;

import java.time.Clock;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class Flight {
    static final long LINK_TIMEOUT = 30_000;
    static final double GAIN = 0.4;
    static final int LOAD = 30;
    static final int CHECK = 4;
    static final int WAIT = 60;
    static final int RECHECK = 10;
    static final int LOWER = 20;
    static final int LOOK = 90;
    static final double LOW = 15;

    final int missionId;
    final String code;
    final String type;
    final String name;
    final int droneId;
    final String droneCode;
    final double airspeed;
    final double cruise;
    final double drain;
    final double[] home;
    final double[] wind;
    final double rho;
    final double kick;
    final Random rnd;
    final Set<String> armed = new HashSet<>();
    final List<Alert> events = new ArrayList<>();
    final List<String> signals = new ArrayList<>();
    final List<FlightEvent> marks = new ArrayList<>();
    final Map<Integer, Plan.Stop> stops;
    final double[][] winds = new double[3][5];
    final String points;
    final boolean device;
    final long launched = System.currentTimeMillis();

    Clock clock = Clock.systemDefaultZone();

    List<double[]> path;
    double total;
    double alt;
    long seen = launched;
    boolean heard;
    double start = 100;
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
    Plan.Stop hold;
    String sub;
    int left;
    int waited;
    int people;
    boolean detouring;
    boolean crowded;
    String after;

    Flight(Mission m, Drone d, Weather w, Plan p) {
        missionId = m.getId();
        code = m.getCode();
        type = m.getType() == null ? "PATROL" : m.getType();
        name = m.getName();
        droneId = d.getId();
        droneCode = d.getCode();
        airspeed = m.getSpeed();
        cruise = m.getAltitude();
        alt = cruise;
        drain = 100.0 / (d.getModel().getMaxFlightMin() * 60);
        device = d.isDevice();
        path = new ArrayList<>(p.pts);
        stops = new HashMap<>(p.stops);
        points = p.svg();
        home = path.get(0).clone();
        wind = FlightPath.wind(w.getWindSpeed(), w.getWindDir());
        double sigma = Gust.sigma(w.getTurbulence());
        rho = Math.exp(-airspeed / Gust.LENGTH);
        kick = sigma * Math.sqrt(1 - rho * rho);
        rnd = new Random(missionId * 7919L);
        gx = sigma * rnd.nextGaussian();
        gy = sigma * rnd.nextGaussian();
        total = Plan.length(path);
        x = home[0];
        y = home[1];
        if (w.getWindSpeed() > 0.8 * d.getModel().getMaxWind()) {
            raise("WIND", "WIND", "WARN", String.format("起飞时风速 %.1f m/s，接近抗风上限", w.getWindSpeed()));
        }
        if (stops.containsKey(0)) {
            arrive(stops.get(0));
        } else {
            mark("INFO", "起飞");
        }
    }

    void step(List<NoFlyZone> zones) {
        if (done) {
            return;
        }
        if (sub != null) {
            stay(zones);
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
        e += push - GAIN * e;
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
                mark("INFO", "降落");
                return;
            }
            Plan.Stop s = stops.get(seg);
            if (s != null) {
                x = q[0];
                y = q[1];
                along = 0;
                e = 0;
                arrive(s);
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
            cancel("电量耗尽");
        }
    }

    void sense(double[] s) {
        double[] a = winds[WindField.zone(x)];
        double r = Math.toRadians(s[1]);
        a[0]++;
        a[1] += s[0] * Math.sin(r);
        a[2] += s[0] * Math.cos(r);
        a[3] += s[0];
        a[4] += s[0] * s[0];
    }

    void report(double nx, double ny, double h, double v, double bat, List<NoFlyZone> zones) {
        long now = System.currentTimeMillis();
        double mx = nx - x;
        double my = ny - y;
        if (heard) {
            distance += Math.hypot(mx, my);
        } else {
            start = bat;
        }
        if (Math.hypot(mx, my) > 0.5) {
            heading = (Math.toDegrees(Math.atan2(mx, -my)) + 360) % 360;
        }
        x = nx;
        y = ny;
        alt = h;
        speed = v;
        battery = bat;
        seen = now;
        heard = true;
        seconds = (int) ((now - launched) / 1000);
        armed.remove("LINK");
        e = locate(mx, my);
        check(zones);
    }

    void land() {
        if (!returning && covered < 0.9 * total) {
            cancel("航线没飞完就降落");
        } else {
            done = true;
            mark("INFO", "降落");
        }
    }

    void cancel(String why) {
        done = true;
        returning = true;
        reason = why;
        mark("DANGER", why);
    }

    boolean silent(long now) {
        return now - seen > LINK_TIMEOUT;
    }

    void watch(long now) {
        if (silent(now)) {
            raise("LINK", "LINK", "DANGER", "超过 30 秒没有上报位置");
        }
    }

    Telemetry sample(double dz) {
        Telemetry t = new Telemetry();
        t.setMissionId(missionId);
        t.setTs(new Date());
        t.setLng(Geo.lng(x));
        t.setLat(Geo.lat(y));
        t.setAlt(round(Math.max(0, alt + dz)));
        t.setSpeed(round(speed));
        t.setBattery((int) Math.max(0, Math.round(battery)));
        t.setDeviation(round(Math.abs(e)));
        return t;
    }

    void recall(String why) {
        if (returning || done) {
            return;
        }
        returning = true;
        reason = why;
        mark("DANGER", why);
        path = new ArrayList<>(List.of(new double[]{x, y}, home));
        stops.clear();
        sub = null;
        hold = null;
        detouring = false;
        alt = cruise;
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
        return new FlightView(missionId, code, type, Mission.typeName(type), name, droneCode, round(x), round(y),
                round(alt), round(speed), round(battery), round(Math.abs(e)), progress, Math.round(heading), phase(),
                device, points);
    }

    private void arrive(Plan.Stop s) {
        boolean backup = detouring;
        hold = s;
        detouring = false;
        speed = 0;
        switch (s.kind) {
            case "LOAD" -> {
                sub = "LOAD";
                left = LOAD;
                alt = 0;
                mark("INFO", "到达取货点，落地装货");
            }
            case "LOOK" -> {
                sub = "LOOK";
                left = LOOK;
                alt = 30;
                signals.add("ARRIVED");
                mark("INFO", "到达上报现场上空，降到 30 米核实");
            }
            default -> {
                sub = "CHECK";
                left = CHECK;
                alt = LOW;
                mark("INFO", (backup ? "到达备用投放点" : "到达送达点") + "上空，降到 15 米检查吊放区");
            }
        }
    }

    private void stay(List<NoFlyZone> zones) {
        seconds++;
        battery -= "LOAD".equals(sub) ? drain * 0.2 : drain;
        speed = 0;
        check(zones);
        if (sub == null || --left > 0) {
            return;
        }
        switch (sub) {
            case "CHECK" -> {
                people = look(-1);
                if (hold.urgent) {
                    mark("INFO", "急救物资，现场有人接应，直接吊放");
                    lower();
                } else if (people <= 2) {
                    mark("INFO", "吊放区内 " + people + " 人，开始吊放");
                    lower();
                } else {
                    mark("WARN", "吊放区内有 " + people + " 人，喊话请人员散开");
                    sub = "WAIT";
                    left = RECHECK;
                    waited = 0;
                }
            }
            case "WAIT" -> {
                waited += RECHECK;
                people = look(people);
                if (people <= 2) {
                    mark("INFO", "等了 " + waited + " 秒，人员散开，开始吊放");
                    lower();
                } else if (waited < WAIT) {
                    left = RECHECK;
                } else if (hold.detour != null) {
                    mark("WARN", "等了 " + WAIT + " 秒仍有 " + people + " 人，转往备用投放点");
                    toBackup();
                } else {
                    mark("DANGER", "等了 " + WAIT + " 秒仍有 " + people + " 人，不安全，货物带回");
                    signals.add("UNDELIVERED");
                    after = "未能投放，带回";
                    leave();
                }
            }
            case "LOWER" -> {
                mark("INFO", "吊放完成，返航");
                signals.add("DELIVERED");
                after = "已投放，返航";
                leave();
            }
            case "LOOK" -> {
                mark("INFO", "现场核实结束，返航");
                after = "核实完毕，返航";
                leave();
            }
            default -> {
                mark("INFO", "装货完成，起飞");
                leave();
            }
        }
    }

    private void mark(String level, String text) {
        FlightEvent m = new FlightEvent();
        m.setMissionId(missionId);
        m.setTs(new Date());
        m.setLng(Geo.lng(x));
        m.setLat(Geo.lat(y));
        m.setLevel(level);
        m.setText(text);
        marks.add(m);
    }

    private int look(int before) {
        LocalTime t = LocalTime.now(clock);
        int n = before < 0 ? Crowd.count(hold.place, t, rnd) : Crowd.next(before, hold.place, t, rnd);
        return crowded ? Math.max(n, 4) : n;
    }

    private void lower() {
        sub = "LOWER";
        left = LOWER;
    }

    private void leave() {
        sub = null;
        hold = null;
        alt = cruise;
        detouring = false;
    }

    private void toBackup() {
        List<double[]> d = hold.detour;
        List<double[]> back = new ArrayList<>(d);
        Collections.reverse(back);
        List<double[]> add = new ArrayList<>(d.subList(1, d.size()));
        add.addAll(back.subList(1, back.size()));
        Map<Integer, Plan.Stop> moved = new HashMap<>();
        stops.forEach((k, s) -> moved.put(k > seg ? k + add.size() : k, s));
        stops.clear();
        stops.putAll(moved);
        stops.put(seg + d.size() - 1, new Plan.Stop("DROP", hold.place, hold.urgent, null));
        path.addAll(seg + 1, add);
        total += 2 * Plan.length(d);
        sub = null;
        hold = null;
        detouring = true;
        crowded = false;
    }

    private String phase() {
        if (device && silent(System.currentTimeMillis())) {
            return "通信中断";
        }
        if (device && !heard) {
            return "等待上报";
        }
        if (returning) {
            return "返航中";
        }
        if (sub != null) {
            return switch (sub) {
                case "LOAD" -> "装货";
                case "CHECK" -> "检查投放点";
                case "WAIT" -> "等待散开，现场 " + people + " 人";
                case "LOWER" -> "吊放中";
                default -> "现场核实";
            };
        }
        if (detouring) {
            return "转往备用投放点";
        }
        Plan.Stop next = null;
        int at = Integer.MAX_VALUE;
        for (Map.Entry<Integer, Plan.Stop> s : stops.entrySet()) {
            if (s.getKey() > seg && s.getKey() < at) {
                at = s.getKey();
                next = s.getValue();
            }
        }
        if (next != null) {
            return switch (next.kind) {
                case "LOAD" -> "前往取货点";
                case "LOOK" -> "前往现场";
                default -> "前往送达点";
            };
        }
        if (after != null) {
            return after;
        }
        return "SCOUT".equals(type) ? "气象侦察" : "巡检中";
    }

    private double locate(double mx, double my) {
        double moved = Math.hypot(mx, my);
        double want = along + moved;
        for (int i = 0; i < seg; i++) {
            want += length(i);
        }
        int at = seg;
        double on = along;
        double now = want;
        double before = 0;
        double best = Double.MAX_VALUE;
        for (int i = 0; i < path.size() - 1; i++) {
            double[] p = path.get(i);
            double[] q = path.get(i + 1);
            double dx = q[0] - p[0];
            double dy = q[1] - p[1];
            double l = length(i);
            double t = l < 1e-6 ? 0 : Math.max(0, Math.min(1, ((x - p[0]) * dx + (y - p[1]) * dy) / (l * l)));
            double cost = Math.hypot(x - p[0] - t * dx, y - p[1] - t * dy) + 0.1 * Math.abs(before + t * l - want);
            if (moved > 2 && l > 1e-6) {
                cost += 30 * (1 - (mx * dx + my * dy) / moved / l);
            }
            if (cost < best - 1e-9) {
                best = cost;
                at = i;
                on = t * l;
                now = before + on;
            }
            before += l;
        }
        seg = at;
        along = on;
        if (!returning) {
            covered = Math.max(covered, now);
        }
        double off = Double.MAX_VALUE;
        for (int i = Math.max(0, seg - 1); i < Math.min(seg + 2, path.size() - 1); i++) {
            double[] p = path.get(i);
            double[] q = path.get(i + 1);
            off = Math.min(off, Geo.segDist(x, y, p[0], p[1], q[0], q[1]));
        }
        return off;
    }

    private double length(int i) {
        return Math.hypot(path.get(i + 1)[0] - path.get(i)[0], path.get(i + 1)[1] - path.get(i)[1]);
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
            raise("BAT2", "LOW_BATTERY", "DANGER", String.format("电量 %d%%，自动返航", (int) Math.floor(battery)));
            recall("低电量自动返航");
        } else if (battery < 30) {
            raise("BAT1", "LOW_BATTERY", "WARN", String.format("电量 %d%%", (int) Math.floor(battery)));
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
