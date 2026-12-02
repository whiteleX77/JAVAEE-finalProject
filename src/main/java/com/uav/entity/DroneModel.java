package com.uav.entity;

public class DroneModel {
    private Integer id;
    private String name;
    private String maker;
    private Integer maxFlightMin;
    private Double maxSpeed;
    private Double maxWind;
    private Integer weightG;
    private Integer mtowG;
    private String ipRating;
    private String tempRange;
    private String payload;
    private String image;
    private Integer maxPayloadG;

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

    public String getMaker() {
        return maker;
    }

    public void setMaker(String maker) {
        this.maker = maker;
    }

    public Integer getMaxFlightMin() {
        return maxFlightMin;
    }

    public void setMaxFlightMin(Integer maxFlightMin) {
        this.maxFlightMin = maxFlightMin;
    }

    public Double getMaxSpeed() {
        return maxSpeed;
    }

    public void setMaxSpeed(Double maxSpeed) {
        this.maxSpeed = maxSpeed;
    }

    public Double getMaxWind() {
        return maxWind;
    }

    public void setMaxWind(Double maxWind) {
        this.maxWind = maxWind;
    }

    public Integer getWeightG() {
        return weightG;
    }

    public void setWeightG(Integer weightG) {
        this.weightG = weightG;
    }

    public Integer getMtowG() {
        return mtowG;
    }

    public void setMtowG(Integer mtowG) {
        this.mtowG = mtowG;
    }

    public String getIpRating() {
        return ipRating;
    }

    public void setIpRating(String ipRating) {
        this.ipRating = ipRating;
    }

    public String getTempRange() {
        return tempRange;
    }

    public void setTempRange(String tempRange) {
        this.tempRange = tempRange;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Integer getMaxPayloadG() {
        return maxPayloadG;
    }

    public void setMaxPayloadG(Integer maxPayloadG) {
        this.maxPayloadG = maxPayloadG;
    }
}
