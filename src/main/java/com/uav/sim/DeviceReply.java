package com.uav.sim;

public record DeviceReply(int missionId, String code, String command, String reason) {
}
