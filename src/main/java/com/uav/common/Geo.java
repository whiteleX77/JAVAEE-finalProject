package com.uav.common;

public class Geo {
    public static final double LON0 = 112.6621342;
    public static final double LAT0 = 23.278091;
    public static final double KX = 102258.281;
    public static final double KY = 110574.0;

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
}
