package com.uav.entity;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class Route {
    private Integer id;
    private String name;
    private String purpose;
    private Integer altitude;
    private Double speed;
    private Integer length;
    private Integer userId;
    private Date createdAt;
    private String userName;
    private Integer pointCount;
    private List<Waypoint> waypoints = new ArrayList<>();

    public int getMinutes() {
        if (length == null || speed == null || speed <= 0) {
            return 0;
        }
        return (int) Math.ceil(length / speed / 60);
    }

    public String getSvgPoints() {
        return waypoints.stream().map(w -> w.getX() + "," + w.getY()).collect(Collectors.joining(" "));
    }

    public String getPointsText() {
        return waypoints.stream().map(w -> w.getLng() + "," + w.getLat()).collect(Collectors.joining(";"));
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

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public Integer getAltitude() {
        return altitude;
    }

    public void setAltitude(Integer altitude) {
        this.altitude = altitude;
    }

    public Double getSpeed() {
        return speed;
    }

    public void setSpeed(Double speed) {
        this.speed = speed;
    }

    public Integer getLength() {
        return length;
    }

    public void setLength(Integer length) {
        this.length = length;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Integer getPointCount() {
        return pointCount;
    }

    public void setPointCount(Integer pointCount) {
        this.pointCount = pointCount;
    }

    public List<Waypoint> getWaypoints() {
        return waypoints;
    }

    public void setWaypoints(List<Waypoint> waypoints) {
        this.waypoints = waypoints;
    }
}
