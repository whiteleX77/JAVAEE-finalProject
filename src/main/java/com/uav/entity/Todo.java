package com.uav.entity;

import java.util.Date;

public record Todo(String code, String link, String type, String tag, boolean urgent, String status, String state,
                   String title, String sub, Date since, String dept, boolean mine, String action, String label,
                   Double x, Double y) {
}
