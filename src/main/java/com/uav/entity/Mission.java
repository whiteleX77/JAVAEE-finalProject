package com.uav.entity;

import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

public class Mission {
    private Integer id;
    private String code;
    private Integer routeId;
    private Integer droneId;
    private Integer userId;
    private Integer weatherId;
    private String status;
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private Date planTime;
    private Date startTime;
    private Date endTime;
    private Integer distance;
    private Integer batteryUsed;
    private String remark;
    private Date createdAt;
    private String routeName;
    private String droneCode;
    private String modelName;
    private String userName;
    private String type;
    private String title;
    private String path;
    private Integer altitude;
    private Double speed;
    private Integer orderId;

    public String getTypeName() {
        return typeName(type);
    }

    public static String typeName(String type) {
        if (type == null) {
            return "巡检";
        }
        return switch (type) {
            case "DELIVERY" -> "配送";
            case "VERIFY" -> "核实";
            case "SCOUT" -> "气象侦察";
            default -> "巡检";
        };
    }

    public String getName() {
        return title != null ? title : routeName;
    }

    public boolean isAdhoc() {
        return routeId == null;
    }

    public String getStatusName() {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case "PENDING" -> "待执行";
            case "FLYING" -> "执行中";
            case "DONE" -> "已完成";
            case "ABORTED" -> "已中止";
            default -> status;
        };
    }

    public Integer getMinutes() {
        if (startTime == null || endTime == null) {
            return null;
        }
        return (int) Math.ceil((endTime.getTime() - startTime.getTime()) / 60000.0);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Integer getRouteId() {
        return routeId;
    }

    public void setRouteId(Integer routeId) {
        this.routeId = routeId;
    }

    public Integer getDroneId() {
        return droneId;
    }

    public void setDroneId(Integer droneId) {
        this.droneId = droneId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getWeatherId() {
        return weatherId;
    }

    public void setWeatherId(Integer weatherId) {
        this.weatherId = weatherId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getPlanTime() {
        return planTime;
    }

    public void setPlanTime(Date planTime) {
        this.planTime = planTime;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public Integer getDistance() {
        return distance;
    }

    public void setDistance(Integer distance) {
        this.distance = distance;
    }

    public Integer getBatteryUsed() {
        return batteryUsed;
    }

    public void setBatteryUsed(Integer batteryUsed) {
        this.batteryUsed = batteryUsed;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getRouteName() {
        return routeName;
    }

    public void setRouteName(String routeName) {
        this.routeName = routeName;
    }

    public String getDroneCode() {
        return droneCode;
    }

    public void setDroneCode(String droneCode) {
        this.droneCode = droneCode;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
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

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }
}
