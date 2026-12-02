package com.uav.sim;

import com.uav.dao.ForecastDao;
import com.uav.dao.WeatherDao;
import com.uav.entity.Forecast;
import com.uav.entity.Weather;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Date;
import java.util.Random;

@Component
public class WindField {
    public static final String[] ZONES = {"WEST", "CENTER", "EAST"};
    static final double[] FACTOR = {1.15, 0.9, 1.05};
    static final double ALPHA = 0.2;

    @Autowired
    private ForecastDao forecasts;
    @Autowired
    private WeatherDao weathers;

    private double[] base;
    private long at;

    public static int zone(double x) {
        return x < 700 ? 0 : x < 1200 ? 1 : 2;
    }

    public static double sigma(double speed) {
        return 0.18 * speed + 0.3;
    }

    public static double toHeight(double speed10, double alt) {
        return speed10 * Math.pow(Math.max(alt, 10) / 10, ALPHA);
    }

    private double[] truth(int zone, double alt) {
        double[] b = base();
        long day = LocalDate.now().toEpochDay();
        Random d = new Random(day);
        Random z = new Random(day * 31 + zone);
        double bias = Math.max(0.75, Math.min(1.3, 1 + 0.12 * d.nextGaussian()));
        double turn = 12 * d.nextGaussian();
        double speed = b[0] * Math.pow(Math.max(alt, 10) / b[2], ALPHA) * FACTOR[zone] * bias
                * (1 + 0.05 * z.nextGaussian());
        double dir = ((b[1] + turn + 6 * z.nextGaussian()) % 360 + 360) % 360;
        return new double[]{speed, dir, sigma(speed)};
    }

    public double[] sample(double x, double alt, Random rnd) {
        double[] t = truth(zone(x), alt);
        return new double[]{Math.max(0, t[0] + t[2] * rnd.nextGaussian()), (t[1] + 8 * rnd.nextGaussian() + 360) % 360};
    }

    private synchronized double[] base() {
        long now = System.currentTimeMillis();
        if (base == null || now - at > 60_000) {
            Forecast f = forecasts.at(new Date());
            Weather w = f == null ? weathers.last("MANUAL") : null;
            base = f != null ? new double[]{f.getWindSpeed(), f.getWindDir(), 10}
                    : w != null ? new double[]{w.getWindSpeed(), w.getWindDir(), 60} : new double[]{3, 90, 60};
            at = now;
        }
        return base;
    }
}
