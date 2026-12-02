package com.uav.sim;

public class Gust {
    static final double LENGTH = 200;

    public static double sigma(String level) {
        return switch (level == null ? "" : level) {
            case "MODERATE" -> 2.4;
            case "SEVERE" -> 3.6;
            default -> 1.2;
        };
    }

    public static double drift(String level) {
        return 6 * sigma(level);
    }

    public static String level(double sigma) {
        return sigma < 1.8 ? "LIGHT" : sigma < 3.0 ? "MODERATE" : "SEVERE";
    }
}
