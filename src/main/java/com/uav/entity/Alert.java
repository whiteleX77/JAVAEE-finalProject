package com.uav.entity;

import com.uav.common.Geo;

import java.util.Date;

public class Alert {
    private Integer id;
    private Integer missionId;
    private Integer droneId;
    private String type;
    private String level;
    private String message;
    private Double lng;
    private Double lat;
    private String status;
    private Integer handlerId;
    private Date handledAt;
    private String note;
    private Date createdAt;
    private String droneCode;
    private String missionCode;
    private String handlerName;

    public String getTypeName() {
        return typeName(type);
    }

    public static String typeName(String type) {
        if (type == null) {
            return "";
        }
        return switch (type) {
            case "LOW_BATTERY" -> "低电量";
            case "NO_FLY" -> "闯入禁飞区";
            case "DEVIATION" -> "偏航";
            case "WIND" -> "大风";
            case "LINK" -> "通信中断";
            default -> type;
        };
    }

    public String getLevelName() {
        return "DANGER".equals(level) ? "严重" : "一般";
    }

    public Double getX() {
        return lng == null ? null : Math.round(Geo.x(lng) * 10) / 10.0;
    }

    public Double getY() {
        return lat == null ? null : Math.round(Geo.y(lat) * 10) / 10.0;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getMissionId() {
        return missionId;
    }

    public void setMissionId(Integer missionId) {
        this.missionId = missionId;
    }

    public Integer getDroneId() {
        return droneId;
    }

    public void setDroneId(Integer droneId) {
        this.droneId = droneId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getLevel() {
        return level;
    }

    public void setLevel(String level) {
        this.level = level;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getHandlerId() {
        return handlerId;
    }

    public void setHandlerId(Integer handlerId) {
        this.handlerId = handlerId;
    }

    public Date getHandledAt() {
        return handledAt;
    }

    public void setHandledAt(Date handledAt) {
        this.handledAt = handledAt;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getDroneCode() {
        return droneCode;
    }

    public void setDroneCode(String droneCode) {
        this.droneCode = droneCode;
    }

    public String getMissionCode() {
        return missionCode;
    }

    public void setMissionCode(String missionCode) {
        this.missionCode = missionCode;
    }

    public String getHandlerName() {
        return handlerName;
    }

    public void setHandlerName(String handlerName) {
        this.handlerName = handlerName;
    }
}
