package com.uav.entity;

import java.util.Date;

public class Weather {
    private static final String[] DIRS = {"北", "东北", "东", "东南", "南", "西南", "西", "西北"};

    private Integer id;
    private Double windSpeed;
    private Integer windDir;
    private String turbulence;
    private Integer userId;
    private Date recordedAt;
    private String userName;
    private String zone;
    private String source;
    private Integer missionId;

    public String getTurbulenceName() {
        return turbulenceName(turbulence);
    }

    public static String turbulenceName(String turbulence) {
        if (turbulence == null) {
            return "";
        }
        return switch (turbulence) {
            case "MODERATE" -> "中度";
            case "SEVERE" -> "重度";
            default -> "轻度";
        };
    }

    public String getZoneName() {
        return zoneName(zone);
    }

    public static String zoneName(String zone) {
        if (zone == null) {
            return "全校";
        }
        return switch (zone) {
            case "WEST" -> "西区";
            case "CENTER" -> "中区";
            default -> "东区";
        };
    }

    public String getSourceName() {
        if (source == null) {
            return "";
        }
        return switch (source) {
            case "SCOUT" -> "气象侦察实测";
            case "FORECAST" -> "按天气预报估算";
            default -> "人工录入";
        };
    }

    public String getDirName() {
        return windDir == null ? "" : DIRS[(int) Math.round(windDir / 45.0) % 8] + "风";
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Double getWindSpeed() {
        return windSpeed;
    }

    public void setWindSpeed(Double windSpeed) {
        this.windSpeed = windSpeed;
    }

    public Integer getWindDir() {
        return windDir;
    }

    public void setWindDir(Integer windDir) {
        this.windDir = windDir;
    }

    public String getTurbulence() {
        return turbulence;
    }

    public void setTurbulence(String turbulence) {
        this.turbulence = turbulence;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Date getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(Date recordedAt) {
        this.recordedAt = recordedAt;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getZone() {
        return zone;
    }

    public void setZone(String zone) {
        this.zone = zone;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Integer getMissionId() {
        return missionId;
    }

    public void setMissionId(Integer missionId) {
        this.missionId = missionId;
    }
}
