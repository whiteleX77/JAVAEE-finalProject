package com.uav.entity;

import com.uav.common.Geo;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

public class Drone {
    private Integer id;
    private String code;
    private String sn;
    private Integer modelId;
    private String status;
    private String link;
    private Integer batteryCycles;
    private Integer flightMinutes;
    private Double homeLng;
    private Double homeLat;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date purchaseDate;
    private String photo;
    private String remark;
    private Date createdAt;
    private DroneModel model;
    private String duties;

    public boolean isDevice() {
        return "DEVICE".equals(link);
    }

    public boolean can(String duty) {
        return duties != null && ("," + duties + ",").contains("," + duty + ",");
    }

    public String getDutiesName() {
        if (duties == null) {
            return "";
        }
        return duties.replace("PATROL", "巡检").replace("DELIVERY", "配送").replace("SCOUT", "气象侦察")
                .replace(",", "、");
    }

    public String getStatusName() {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case "IDLE" -> "空闲";
            case "RESERVED" -> "已派单";
            case "FLYING" -> "执行中";
            case "MAINTAIN" -> "维护";
            case "RETIRED" -> "退役";
            default -> status;
        };
    }

    public double getHomeX() {
        return Math.round(Geo.x(homeLng) * 10) / 10.0;
    }

    public double getHomeY() {
        return Math.round(Geo.y(homeLat) * 10) / 10.0;
    }

    public String getImage() {
        if (photo != null && !photo.isEmpty()) {
            return photo;
        }
        return model == null ? null : model.getImage();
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

    public String getSn() {
        return sn;
    }

    public void setSn(String sn) {
        this.sn = sn;
    }

    public Integer getModelId() {
        return modelId;
    }

    public void setModelId(Integer modelId) {
        this.modelId = modelId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public Integer getBatteryCycles() {
        return batteryCycles;
    }

    public void setBatteryCycles(Integer batteryCycles) {
        this.batteryCycles = batteryCycles;
    }

    public Integer getFlightMinutes() {
        return flightMinutes;
    }

    public void setFlightMinutes(Integer flightMinutes) {
        this.flightMinutes = flightMinutes;
    }

    public Double getHomeLng() {
        return homeLng;
    }

    public void setHomeLng(Double homeLng) {
        this.homeLng = homeLng;
    }

    public Double getHomeLat() {
        return homeLat;
    }

    public void setHomeLat(Double homeLat) {
        this.homeLat = homeLat;
    }

    public Date getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(Date purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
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

    public DroneModel getModel() {
        return model;
    }

    public void setModel(DroneModel model) {
        this.model = model;
    }

    public String getDuties() {
        return duties;
    }

    public void setDuties(String duties) {
        this.duties = duties;
    }
}
