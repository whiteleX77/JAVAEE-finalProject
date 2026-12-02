package com.uav.sim;

import com.uav.entity.Weather;

import java.util.List;

public interface PathRefiner {
    record Refined(List<double[]> path, String note) {
    }

    Refined refine(List<double[]> path, double[][] zones, Weather w, double airspeed, double alt);
}
