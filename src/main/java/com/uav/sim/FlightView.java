package com.uav.sim;

public record FlightView(int missionId, String code, String type, String typeName, String name, String droneCode,
                         double x, double y, double alt, double speed, double battery, double deviation,
                         int progress, double heading, String phase, boolean device, String points) {
}
