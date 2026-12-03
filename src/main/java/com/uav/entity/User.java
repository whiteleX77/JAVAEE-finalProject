package com.uav.entity;

import java.util.Date;

public class User {
    private Integer id;
    private String username;
    private String password;
    private String salt;
    private String pwdSealed;
    private String realName;
    private String role;
    private String phone;
    private Boolean enabled;
    private Boolean verified;
    private Date createdAt;
    private String dept;
    private Integer placeId;
    private String placeName;

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public boolean isStaff() {
        return "ADMIN".equals(role) || "OPERATOR".equals(role);
    }

    public boolean isTeacher() {
        return "TEACHER".equals(role);
    }

    public boolean isPending() {
        return isTeacher() && Boolean.FALSE.equals(verified);
    }

    public String getRoleName() {
        return roleName(role);
    }

    public static String roleName(String role) {
        if (role == null) {
            return "";
        }
        return switch (role) {
            case "ADMIN" -> "管理员";
            case "OPERATOR" -> "值班员";
            case "TEACHER" -> "教师";
            default -> "学生";
        };
    }

    public Boolean getVerified() {
        return verified;
    }

    public void setVerified(Boolean verified) {
        this.verified = verified;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPwdSealed() {
        return pwdSealed;
    }

    public void setPwdSealed(String pwdSealed) {
        this.pwdSealed = pwdSealed;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getDept() {
        return dept;
    }

    public void setDept(String dept) {
        this.dept = dept;
    }

    public Integer getPlaceId() {
        return placeId;
    }

    public void setPlaceId(Integer placeId) {
        this.placeId = placeId;
    }

    public String getPlaceName() {
        return placeName;
    }

    public void setPlaceName(String placeName) {
        this.placeName = placeName;
    }
}
