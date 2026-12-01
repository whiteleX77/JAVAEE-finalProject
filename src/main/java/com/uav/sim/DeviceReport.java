package com.uav.sim;

public record DeviceReport(String drone, Double lng, Double lat, Double alt, Double speed, Double battery,
                           Boolean landed) {
}
