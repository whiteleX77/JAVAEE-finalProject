package com.uav.sim;

import java.util.List;

public record Replay(int missionId, String code, String name, String typeName, String droneCode, String statusName,
                     String plan, List<double[]> track, List<Mark> marks) {
    public record Mark(double t, double x, double y, String level, String text, String time) {
    }
}
