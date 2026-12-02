package com.uav.entity;

import com.uav.common.Geo;

import java.util.Date;

public class Finding {
    private Integer id;
    private Integer missionId;
    private String category;
    private Boolean urgent;
    private String description;
    private Double lng;
    private Double lat;
    private String photo;
    private String dept;
    private String status;
    private Integer reporterId;
    private String note;
    private Date createdAt;
    private Date handledAt;
    private Date checkedAt;
    private String missionCode;
    private String routeName;
    private String droneCode;
    private String reporterName;
    private String source;
    private Integer verifyMissionId;
    private Boolean verified;
    private String verifyNote;
    private Date arrivedAt;
    private String reporterRole;
    private String reporterPhone;
    private String verifyCode;
    private String verifyStatus;
    private String verifyDrone;
    private Integer stars;

    public String getStatusName() {
        if (status == null) {
            return "";
        }
        return switch (status) {
            case "NEW" -> isPublic() ? "待核实" : "待处理";
            case "VERIFYING" -> "核实中";
            case "FALSE" -> "不属实";
            case "DOING" -> "处理中";
            case "DONE" -> "已处理";
            case "CHECKED" -> "已复核";
            default -> status;
        };
    }

    public boolean isPublic() {
        return "PUBLIC".equals(source);
    }

    public String getSourceName() {
        return isPublic() ? "师生上报" : "无人机巡检";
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

    public Integer getMissionId() {
        return missionId;
    }

    public void setMissionId(Integer missionId) {
        this.missionId = missionId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Boolean getUrgent() {
        return urgent;
    }

    public void setUrgent(Boolean urgent) {
        this.urgent = urgent;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getDept() {
        return dept;
    }

    public void setDept(String dept) {
        this.dept = dept;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getReporterId() {
        return reporterId;
    }

    public void setReporterId(Integer reporterId) {
        this.reporterId = reporterId;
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

    public Date getHandledAt() {
        return handledAt;
    }

    public void setHandledAt(Date handledAt) {
        this.handledAt = handledAt;
    }

    public Date getCheckedAt() {
        return checkedAt;
    }

    public void setCheckedAt(Date checkedAt) {
        this.checkedAt = checkedAt;
    }

    public String getMissionCode() {
        return missionCode;
    }

    public void setMissionCode(String missionCode) {
        this.missionCode = missionCode;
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

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public Integer getVerifyMissionId() {
        return verifyMissionId;
    }

    public void setVerifyMissionId(Integer verifyMissionId) {
        this.verifyMissionId = verifyMissionId;
    }

    public Boolean getVerified() {
        return verified;
    }

    public void setVerified(Boolean verified) {
        this.verified = verified;
    }

    public String getVerifyNote() {
        return verifyNote;
    }

    public void setVerifyNote(String verifyNote) {
        this.verifyNote = verifyNote;
    }

    public Date getArrivedAt() {
        return arrivedAt;
    }

    public void setArrivedAt(Date arrivedAt) {
        this.arrivedAt = arrivedAt;
    }

    public String getReporterPhone() {
        return reporterPhone;
    }

    public void setReporterPhone(String reporterPhone) {
        this.reporterPhone = reporterPhone;
    }

    public String getReporterRole() {
        return reporterRole;
    }

    public void setReporterRole(String reporterRole) {
        this.reporterRole = reporterRole;
    }

    public String getVerifyCode() {
        return verifyCode;
    }

    public void setVerifyCode(String verifyCode) {
        this.verifyCode = verifyCode;
    }

    public String getVerifyStatus() {
        return verifyStatus;
    }

    public void setVerifyStatus(String verifyStatus) {
        this.verifyStatus = verifyStatus;
    }

    public String getVerifyDrone() {
        return verifyDrone;
    }

    public void setVerifyDrone(String verifyDrone) {
        this.verifyDrone = verifyDrone;
    }

    public Integer getStars() {
        return stars;
    }

    public void setStars(Integer stars) {
        this.stars = stars;
    }
}
