package com.uav.entity;

import com.uav.common.Geo;

import java.util.Date;

public class FlightEvent {
    private Long id;
    private Integer missionId;
    private Date ts;
    private Double lng;
    private Double lat;
    private String level;
    private String text;

    public double getX() {
        return Math.round(Geo.x(lng) * 10) / 10.0;
    }

    public double getY() {
        return Math.round(Geo.y(lat) * 10) / 10.0;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getMissionId() {
        return missionId;
    }

    public void setMissionId(Integer missionId) {
        this.missionId = missionId;
    }

    public Date getTs() {
        return ts;
    }

    public void setTs(Date ts) {
        this.ts = ts;
    }

    public Double getLng() {
        return lng;
    }

    public void setLng(Double lng) {
        this.lng = lng;
    }

    public Double getLat() {
        return lat;
    }

    public void setLat(Double lat) {
        this.lat = lat;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}
