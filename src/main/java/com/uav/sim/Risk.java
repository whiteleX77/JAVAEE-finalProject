package com.uav.sim;

import com.uav.entity.Weather;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Risk {
    public static final String OK = "可飞";
    public static final String CAUTION = "谨慎";
    public static final String NO = "不建议";

    private String verdict = OK;
    private final List<String> reasons = new ArrayList<>();
    private final Map<String, String> metrics = new LinkedHashMap<>();
    private String method = "风扰评估";
    private String driftName = "预计最大偏航";
    private double length;
    private double seconds;
    private double battery;
    private double windSpeed;
    private double maxWind;
    private double drift;
    private String windNote;
    private Weather weather;

    public boolean isRejected() {
        return NO.equals(verdict);
    }

    public int getMinutes() {
        return (int) Math.ceil(seconds / 60);
    }

    public void caution(String why) {
        if (OK.equals(verdict)) {
            verdict = CAUTION;
            reasons.clear();
        }
        reasons.add(why);
    }

    public void reject(String why) {
        if (OK.equals(verdict)) {
            reasons.clear();
        }
        verdict = NO;
        reasons.add(0, why);
    }

    public void metric(String name, String value) {
        metrics.put(name, value);
    }

    public String getVerdict() {
        return verdict;
    }

    public void setVerdict(String verdict) {
        this.verdict = verdict;
    }

    public List<String> getReasons() {
        return reasons;
    }

    public Map<String, String> getMetrics() {
        return metrics;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getDriftName() {
        return driftName;
    }

    public void setDriftName(String driftName) {
        this.driftName = driftName;
    }

    public double getLength() {
        return length;
    }

    public void setLength(double length) {
        this.length = length;
    }

    public double getSeconds() {
        return seconds;
    }

    public void setSeconds(double seconds) {
        this.seconds = seconds;
    }

    public double getBattery() {
        return battery;
    }

    public void setBattery(double battery) {
        this.battery = battery;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(double windSpeed) {
        this.windSpeed = windSpeed;
    }

    public double getMaxWind() {
        return maxWind;
    }

    public void setMaxWind(double maxWind) {
        this.maxWind = maxWind;
    }

    public double getDrift() {
        return drift;
    }

    public void setDrift(double drift) {
        this.drift = drift;
    }

    public String getWindNote() {
        return windNote;
    }

    public void setWindNote(String windNote) {
        this.windNote = windNote;
    }

    public Weather getWeather() {
        return weather;
    }

    public void setWeather(Weather weather) {
        this.weather = weather;
    }
}
