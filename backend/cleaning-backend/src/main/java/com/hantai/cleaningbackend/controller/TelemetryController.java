package com.hantai.cleaningbackend.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hantai.cleaningbackend.common.Result;
import com.hantai.cleaningbackend.entity.Telemetry;
import com.hantai.cleaningbackend.mapper.TelemetryMapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/telemetry")
public class TelemetryController {

    @Resource
    private TelemetryMapper telemetryMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // 新增接口：直接从 Redis 获取所有设备的最新状态（极速响应）
    @GetMapping("/latest")
    public Result<List<Telemetry>> getLatestTelemetry() {
        List<Telemetry> resultList = new ArrayList<>();
        // 查出所有以 telemetry:latest: 开头的 Key
        Set<String> keys = redisTemplate.keys("telemetry:latest:*");

        if (keys != null) {
            for (String key : keys) {
                String json = redisTemplate.opsForValue().get(key);
                try {
                    // 解析 JSON，组装返回给前端
                    var jsonNode = objectMapper.readTree(json);
                    Telemetry t = new Telemetry();
                    t.setDroneSn(key.split(":")[2]);
                    t.setLongitude(java.math.BigDecimal.valueOf(jsonNode.get("lon").asDouble()));
                    t.setLatitude(java.math.BigDecimal.valueOf(jsonNode.get("lat").asDouble()));
                    t.setAltitude(java.math.BigDecimal.valueOf(jsonNode.get("alt").asDouble()));
                    t.setWaterPressure(java.math.BigDecimal.valueOf(jsonNode.get("pressure").asDouble()));
                    t.setCreatedAt(LocalDateTime.now());
                    resultList.add(t);
                } catch (Exception e) {
                    // 忽略单条解析错误
                }
            }
        }
        return Result.ok(resultList);
    }

    // 保留原有的历史查询（供后续做报表用）
    @GetMapping("/list")
    public Result<List<Telemetry>> list() {
        return Result.ok(telemetryMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Telemetry>()
                        .orderByDesc(Telemetry::getCreatedAt)
                        .last("LIMIT 200")
        ));
    }
}