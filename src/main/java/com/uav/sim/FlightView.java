package com.uav.sim;

public record FlightView(int missionId, String code, String droneCode, String modelName, int routeId,
                         String routeName, double x, double y, double alt, double speed, double battery,
                         double deviation, int progress, double heading, String phase, double homeX, double homeY,
                         int seconds, boolean device) {
}
