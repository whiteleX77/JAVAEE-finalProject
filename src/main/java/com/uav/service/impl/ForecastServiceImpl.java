package com.uav.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.uav.aop.Log;
import com.uav.common.BizException;
import com.uav.dao.ForecastDao;
import com.uav.entity.Forecast;
import com.uav.service.ForecastService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

@Service
public class ForecastServiceImpl implements ForecastService {
    private static final String URL = "https://api.met.no/weatherapi/locationforecast/2.0/compact?lat=23.2727&lon=112.6705";
    private static final ObjectMapper JSON = new ObjectMapper();

    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    @Autowired
    private ForecastDao dao;

    @Override
    @Log("获取天气预报")
    public int fetch() {
        HttpRequest req = HttpRequest.newBuilder(URI.create(URL)).timeout(Duration.ofSeconds(20))
                .header("User-Agent", "campus-uav-platform/1.0").GET().build();
        HttpResponse<String> resp;
        try {
            resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new BizException("连不上天气预报服务，请稍后再试");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BizException("获取天气预报被中断");
        }
        if (resp.statusCode() != 200) {
            throw new BizException("天气预报服务返回 " + resp.statusCode() + "，请稍后再试");
        }
        JsonNode series;
        try {
            series = JSON.readTree(resp.body()).path("properties").path("timeseries");
        } catch (IOException e) {
            throw new BizException("天气预报数据格式不对");
        }
        Instant end = Instant.now().plus(48, ChronoUnit.HOURS);
        int n = 0;
        for (JsonNode s : series) {
            Instant t = Instant.parse(s.path("time").asText());
            if (t.isAfter(end)) {
                break;
            }
            JsonNode d = s.path("data").path("instant").path("details");
            if (!d.has("wind_speed") || !d.has("wind_from_direction")) {
                continue;
            }
            Forecast f = new Forecast();
            f.setForTime(Date.from(t));
            f.setWindSpeed(Math.round(d.get("wind_speed").asDouble() * 10) / 10.0);
            f.setWindDir((int) Math.round(d.get("wind_from_direction").asDouble()) % 360);
            f.setTemperature(d.has("air_temperature") ? d.get("air_temperature").asDouble() : null);
            dao.save(f);
            n++;
        }
        if (n == 0) {
            throw new BizException("天气预报里没有逐小时风况");
        }
        return n;
    }

    @Override
    public List<Forecast> upcoming(int hours) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.HOURS);
        return dao.between(Date.from(now), Date.from(now.plus(hours, ChronoUnit.HOURS)));
    }

    @Override
    public Date lastFetch() {
        return dao.lastFetch();
    }
}
