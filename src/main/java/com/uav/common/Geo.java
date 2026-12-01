package com.uav.common;

public class Geo {
    public static final double LON0 = 112.6621342;
    public static final double LAT0 = 23.278091;
    public static final double KX = 102258.281;
    public static final double KY = 110574.0;
    public static final double W = 1720;
    public static final double H = 1200;

    public static double x(double lng) {
        return (lng - LON0) * KX;
    }

    public static double y(double lat) {
        return (LAT0 - lat) * KY;
    }

    public static double lng(double x) {
        return LON0 + x / KX;
    }

    public static double lat(double y) {
        return LAT0 - y / KY;
    }

    public static boolean onMap(double lng, double lat) {
        double x = x(lng);
        double y = y(lat);
        return x >= 0 && x <= W && y >= 0 && y <= H;
    }

    public static double segDist(double px, double py, double ax, double ay, double bx, double by) {
        double dx = bx - ax;
        double dy = by - ay;
        double len2 = dx * dx + dy * dy;
        double t = len2 == 0 ? 0 : Math.max(0, Math.min(1, ((px - ax) * dx + (py - ay) * dy) / len2));
        return Math.hypot(px - ax - t * dx, py - ay - t * dy);
    }
}
