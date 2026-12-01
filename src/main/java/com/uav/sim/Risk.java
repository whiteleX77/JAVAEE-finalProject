package com.uav.sim;

import java.util.ArrayList;
import java.util.List;

public class Risk {
    public static final String OK = "可飞";
    public static final String CAUTION = "谨慎";
    public static final String NO = "不建议";

    private String verdict;
    private final List<String> reasons = new ArrayList<>();
    private double length;
    private double seconds;
    private double battery;
    private double windSpeed;
    private double maxWind;
    private double sigma;
    private double scale;
    private double devMean;
    private double devP95;
    private int scenarios;
    private int hits;
    private Double marginMean;

    public boolean isRejected() {
        return NO.equals(verdict);
    }

    public int getMinutes() {
        return (int) Math.ceil(seconds / 60);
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

    public double getSigma() {
        return sigma;
    }

    public void setSigma(double sigma) {
        this.sigma = sigma;
    }

    public double getScale() {
        return scale;
    }

    public void setScale(double scale) {
        this.scale = scale;
    }

    public double getDevMean() {
        return devMean;
    }

    public void setDevMean(double devMean) {
        this.devMean = devMean;
    }

    public double getDevP95() {
        return devP95;
    }

    public void setDevP95(double devP95) {
        this.devP95 = devP95;
    }

    public int getScenarios() {
        return scenarios;
    }

    public void setScenarios(int scenarios) {
        this.scenarios = scenarios;
    }

    public int getHits() {
        return hits;
    }

    public void setHits(int hits) {
        this.hits = hits;
    }

    public Double getMarginMean() {
        return marginMean;
    }

    public void setMarginMean(Double marginMean) {
        this.marginMean = marginMean;
    }
}
