package com.uav.sim;

import java.time.LocalTime;
import java.util.Random;

public class Crowd {
    private static final int[] BELL = {580, 700, 970, 1090, 1270};
    private static final double STAY = 0.65;
    private static final double COME = 0.25;

    public static double mean(String type, LocalTime t) {
        int m = t.getHour() * 60 + t.getMinute();
        if (type == null) {
            return 3;
        }
        return switch (type) {
            case "食堂" -> in(m, 690, 780) || in(m, 1020, 1110) ? 5 : 0.8;
            case "教学楼" -> bell(m) ? 4 : 1;
            case "宿舍" -> in(m, 1050, 1380) || in(m, 720, 840) ? 2.5 : 0.8;
            case "快递站" -> in(m, 720, 780) || in(m, 1020, 1140) ? 4 : 1.5;
            case "体育馆" -> in(m, 960, 1260) ? 3 : 1;
            case "图书馆" -> in(m, 480, 1320) ? 1.5 : 0.3;
            default -> in(m, 480, 1080) ? 1 : 0.3;
        };
    }

    public static int count(String type, LocalTime t, Random rnd) {
        return poisson(mean(type, t), rnd);
    }

    public static int next(int people, String type, LocalTime t, Random rnd) {
        int stay = 0;
        for (int i = 0; i < people; i++) {
            stay += rnd.nextDouble() < STAY ? 1 : 0;
        }
        return stay + poisson(COME * mean(type, t), rnd);
    }

    private static int poisson(double mean, Random rnd) {
        double l = Math.exp(-mean);
        int k = 0;
        for (double p = rnd.nextDouble(); p > l; p *= rnd.nextDouble()) {
            k++;
        }
        return k;
    }

    private static boolean in(int m, int from, int to) {
        return m >= from && m < to;
    }

    private static boolean bell(int m) {
        for (int b : BELL) {
            if (m >= b - 5 && m < b + 20) {
                return true;
            }
        }
        return false;
    }
}
