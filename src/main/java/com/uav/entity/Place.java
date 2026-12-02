package com.uav.entity;

import com.uav.common.Geo;

public class Place {
    private Integer id;
    private String name;
    private String type;
    private Double lng;
    private Double lat;
    private Double backupLng;
    private Double backupLat;
    private String note;

    public double getX() {
        return Math.round(Geo.x(lng) * 10) / 10.0;
    }

    public double getY() {
        return Math.round(Geo.y(lat) * 10) / 10.0;
    }

    public Double getBx() {
        return backupLng == null ? null : Math.round(Geo.x(backupLng) * 10) / 10.0;
    }

    public Double getBy() {
        return backupLat == null ? null : Math.round(Geo.y(backupLat) * 10) / 10.0;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public Double getBackupLng() {
        return backupLng;
    }

    public void setBackupLng(Double backupLng) {
        this.backupLng = backupLng;
    }

    public Double getBackupLat() {
        return backupLat;
    }

    public void setBackupLat(Double backupLat) {
        this.backupLat = backupLat;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
