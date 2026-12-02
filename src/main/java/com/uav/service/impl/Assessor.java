package com.uav.service.impl;

import com.uav.dao.ZoneDao;
import com.uav.entity.Drone;
import com.uav.entity.Weather;
import com.uav.service.WeatherService;
import com.uav.sim.Plan;
import com.uav.sim.Risk;
import com.uav.sim.RiskEvaluator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class Assessor {
    @Autowired
    private RiskEvaluator evaluator;
    @Autowired
    private WeatherService weather;
    @Autowired
    private ZoneDao zoneDao;

    public Risk assess(Plan p, Drone d, double v, double alt, long seed) {
        return assess(p, d, v, alt, seed, null);
    }

    public Risk assess(Plan p, Drone d, double v, double alt, long seed, Weather fixed) {
        WeatherService.Wind wind = fixed == null ? weather.forPath(p.pts)
                : new WeatherService.Wind(fixed, fixed.getZoneName() + fixed.getSourceName() + "记录", null);
        Weather w = wind.weather();
        Risk r = evaluator.evaluate(p.pts, p.hover(), v, alt, w, d.getModel(), zoneDao.enabled(),
                seed + (w.getId() == null ? 0 : w.getId()));
        r.setWeather(w);
        r.setWindNote(wind.note());
        if (wind.caution() != null) {
            r.caution(wind.caution());
        }
        Plan.Stop drop = p.drop();
        double limit = drop == null ? 0 : drop.urgent ? Plan.URGENT_WIND : Plan.DROP_WIND;
        if (drop != null && w.getWindSpeed() > limit) {
            r.reject(String.format("风速 %.1f m/s 超过%s配送的吊运上限 %.1f m/s，吊着的货会大幅摆动", w.getWindSpeed(),
                    drop.urgent ? "急救" : "普通", limit));
        }
        return r;
    }
}
