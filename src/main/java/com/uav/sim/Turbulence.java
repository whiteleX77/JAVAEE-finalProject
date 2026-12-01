package com.uav.sim;

public class Turbulence {
    private static final double FT = 0.3048;
    private static final double KT = 0.514444;

    public static double w20(String level) {
        double kt = switch (level == null ? "" : level) {
            case "MODERATE" -> 30;
            case "SEVERE" -> 45;
            default -> 15;
        };
        return kt * KT;
    }

    public static double sigma(String level, double altM) {
        double h = feet(altM);
        return 0.1 * w20(level) / Math.pow(0.177 + 0.000823 * h, 0.4);
    }

    public static double scale(double altM) {
        double h = feet(altM);
        return h / Math.pow(0.177 + 0.000823 * h, 1.2) * FT;
    }

    private static double feet(double altM) {
        return Math.max(10, Math.min(1000, altM / FT));
    }
}
