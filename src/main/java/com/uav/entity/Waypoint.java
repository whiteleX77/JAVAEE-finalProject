package com.uav.entity;

import com.uav.common.Geo;

public class Waypoint {
    private Integer id;
    private Integer routeId;
    private Integer seq;
    private Double lng;
    private Double lat;

    public Waypoint() {
    }

    public Waypoint(int seq, double lng, double lat) {
        this.seq = seq;
        this.lng = lng;
        this.lat = lat;
    }

    public double getX() {
        return Math.round(Geo.x(lng) * 10) / 10.0;
    }

    public double getY() {
        return Math.round(Geo.y(lat) * 10) / 10.0;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getRouteId() {
        return routeId;
    }

    public void setRouteId(Integer routeId) {
        this.routeId = routeId;
    }

    public Integer getSeq() {
        return seq;
    }

    public void setSeq(Integer seq) {
        this.seq = seq;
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
}
