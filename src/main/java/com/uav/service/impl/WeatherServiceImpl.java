package com.uav.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.common.Checks;
import com.uav.dao.ForecastDao;
import com.uav.dao.MissionDao;
import com.uav.dao.WeatherDao;
import com.uav.entity.Forecast;
import com.uav.entity.Mission;
import com.uav.entity.Weather;
import com.uav.service.WeatherService;
import com.uav.sim.Gust;
import com.uav.sim.WindField;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class WeatherServiceImpl implements WeatherService {
    private static final List<String> ORDER = List.of("LIGHT", "MODERATE", "SEVERE");
    private static final long STALE = 6 * 3600_000L;

    @Autowired
    private WeatherDao dao;
    @Autowired
    private ForecastDao forecasts;
    @Autowired
    private MissionDao missionDao;

    @Override
    public Weather current() {
        return dao.latest();
    }

    @Override
    public Weather get(int id) {
        return dao.get(id);
    }

    @Override
    public Map<String, Weather> zones() {
        Map<String, Weather> m = new LinkedHashMap<>();
        for (String z : WindField.ZONES) {
            m.put(z, dao.latestIn(z));
        }
        return m;
    }

    @Override
    public Weather lastScout() {
        return dao.last("SCOUT");
    }

    @Override
    public boolean scoutedToday() {
        Weather s = lastScout();
        return s != null && !s.getRecordedAt().before(today());
    }

    @Override
    public PageInfo<Weather> page(String turbulence, String source, int page) {
        PageHelper.startPage(page, 10);
        return new PageInfo<>(dao.find(turbulence, source));
    }

    @Override
    public List<Weather> byMission(int missionId) {
        return dao.byMission(missionId);
    }

    @Override
    @Log("录入风况")
    public void record(Weather w, int userId) {
        if (w.getWindSpeed() == null || w.getWindSpeed() < 0 || w.getWindSpeed() > 30) {
            throw new BizException("风速要在 0 到 30 米每秒之间");
        }
        if (w.getWindDir() == null || w.getWindDir() < 0 || w.getWindDir() > 359) {
            throw new BizException("风向要在 0 到 359 度之间");
        }
        Checks.oneOf(ORDER, w.getTurbulence(), "请选择湍流等级");
        if (w.getZone() != null && w.getZone().isBlank()) {
            w.setZone(null);
        }
        if (w.getZone() != null && !List.of(WindField.ZONES).contains(w.getZone())) {
            throw new BizException("测风区只能选全校、西区、中区或东区");
        }
        w.setSource("MANUAL");
        w.setMissionId(null);
        w.setUserId(userId);
        dao.insert(w);
    }

    @Override
    public Wind forPath(List<double[]> path) {
        boolean[] in = new boolean[3];
        in[WindField.zone(path.get(0)[0])] = true;
        for (int i = 0; i + 1 < path.size(); i++) {
            double[] a = path.get(i);
            double[] b = path.get(i + 1);
            int n = Math.max(1, (int) Math.ceil(Math.hypot(b[0] - a[0], b[1] - a[1]) / 20));
            for (int k = 0; k <= n; k++) {
                in[WindField.zone(a[0] + (b[0] - a[0]) * k / n)] = true;
            }
        }
        Weather pick = null;
        for (int z = 0; z < 3; z++) {
            Weather w = in[z] ? dao.latestIn(WindField.ZONES[z]) : null;
            if (w != null && (pick == null || w.getWindSpeed() > pick.getWindSpeed())) {
                pick = w;
            }
        }
        String caution = null;
        if (pick == null) {
            pick = estimate();
            caution = "还没有实测风况，按天气预报估算，起飞前最好先做一次气象侦察";
        } else if (!scoutedToday()) {
            caution = "今天还没做气象侦察，风况取自" + when(pick) + "的" + pick.getSourceName() + "记录";
        } else if (System.currentTimeMillis() - pick.getRecordedAt().getTime() > STALE) {
            caution = "风况是" + when(pick) + "测的，已超过 6 小时，建议重新侦察";
        }
        String note = pick.getZoneName() + "，" + when(pick) + pick.getSourceName() + "，"
                + String.format("%.1f m/s %s，%s湍流", pick.getWindSpeed(), pick.getDirName(), pick.getTurbulenceName());
        return new Wind(pick, note, caution);
    }

    @Override
    @Transactional
    public void scouted(int missionId, double[][] winds) {
        Mission m = missionDao.get(missionId);
        Weather[] got = new Weather[3];
        Weather worst = null;
        for (int z = 0; z < 3; z++) {
            double[] a = winds[z];
            if (a[0] < 20) {
                continue;
            }
            double mean = a[3] / a[0];
            double sd = Math.sqrt(Math.max(0, a[4] / a[0] - mean * mean));
            Weather w = new Weather();
            w.setWindSpeed(Math.round(mean * 10) / 10.0);
            w.setWindDir((int) Math.round((Math.toDegrees(Math.atan2(a[1], a[2])) + 360) % 360) % 360);
            w.setTurbulence(Gust.level(sd));
            w.setZone(WindField.ZONES[z]);
            w.setSource("SCOUT");
            w.setMissionId(missionId);
            w.setUserId(m.getUserId());
            got[z] = w;
            if (worst == null || w.getWindSpeed() > worst.getWindSpeed()) {
                worst = w;
            }
        }
        if (worst == null) {
            return;
        }
        Weather all = new Weather();
        all.setWindSpeed(worst.getWindSpeed());
        all.setWindDir(worst.getWindDir());
        String level = "LIGHT";
        for (Weather w : got) {
            if (w != null && ORDER.indexOf(w.getTurbulence()) > ORDER.indexOf(level)) {
                level = w.getTurbulence();
            }
        }
        all.setTurbulence(level);
        all.setSource("SCOUT");
        all.setMissionId(missionId);
        all.setUserId(m.getUserId());
        dao.insert(all);
        for (Weather w : got) {
            if (w != null) {
                dao.insert(w);
            }
        }
    }

    private Weather estimate() {
        Forecast f = forecasts.at(new Date());
        if (f == null) {
            throw new BizException("还没有风况记录，请先做一次气象侦察，或在风况页录入当前风况");
        }
        double speed = Math.round(WindField.toHeight(f.getWindSpeed(), 60) * 10) / 10.0;
        Weather w = new Weather();
        w.setWindSpeed(speed);
        w.setWindDir(f.getWindDir());
        w.setTurbulence(Gust.level(WindField.sigma(speed)));
        w.setSource("FORECAST");
        w.setRecordedAt(new Date());
        return w;
    }

    private static String when(Weather w) {
        boolean today = !w.getRecordedAt().before(today());
        return new SimpleDateFormat(today ? "今天 HH:mm " : "M 月 d 日 HH:mm ").format(w.getRecordedAt());
    }

    private static Date today() {
        return Date.from(LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
