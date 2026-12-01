package com.uav.sim;

import com.uav.common.Geo;
import com.uav.entity.Drone;
import com.uav.entity.Route;
import com.uav.entity.Waypoint;

import java.util.ArrayList;
import java.util.List;

public class FlightPath {
    public static List<double[]> of(Route r, Drone d) {
        List<double[]> path = new ArrayList<>();
        double[] home = {Geo.x(d.getHomeLng()), Geo.y(d.getHomeLat())};
        path.add(home);
        for (Waypoint w : r.getWaypoints()) {
            path.add(new double[]{Geo.x(w.getLng()), Geo.y(w.getLat())});
        }
        path.add(home.clone());
        return path;
    }

    public static double groundSpeed(double[] a, double[] b, double v, double wx, double wy) {
        double l = Math.hypot(b[0] - a[0], b[1] - a[1]);
        double ux = (b[0] - a[0]) / l;
        double uy = (b[1] - a[1]) / l;
        double tail = wx * ux + wy * uy;
        double cross = wx * uy - wy * ux;
        if (Math.abs(cross) >= v) {
            return -1;
        }
        return Math.sqrt(v * v - cross * cross) + tail;
    }

    public static double[] wind(double speed, int fromDeg) {
        double to = Math.toRadians(fromDeg + 180);
        return new double[]{speed * Math.sin(to), -speed * Math.cos(to)};
    }
}
