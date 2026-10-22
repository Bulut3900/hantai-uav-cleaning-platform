package com.hantai.cleaningbackend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hantai.cleaningbackend.entity.Telemetry;
import com.hantai.cleaningbackend.mapper.TelemetryMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class TelemetryListenerService {

    @Resource
    private TelemetryMapper telemetryMapper;

    @Resource
    private com.hantai.cleaningbackend.mapper.DroneMapper droneMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    // 监听 mqttInputChannel 通道的消息
    @ServiceActivator(inputChannel = "mqttInputChannel")
    public void handleMessage(Message<?> message) {
        String payload = message.getPayload().toString();
        String topic = message.getHeaders().get("mqtt_receivedTopic").toString();
        String droneSn = topic.split("/")[1];

        try {
            // 【新增逻辑】如果是状态消息
            if (topic.endsWith("/status")) {
                JsonNode json = objectMapper.readTree(payload);
                if ("FINISHED".equals(json.get("status").asText())) {
                    com.hantai.cleaningbackend.entity.Drone drone = droneMapper.selectOne(
                            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.hantai.cleaningbackend.entity.Drone>()
                                    .eq(com.hantai.cleaningbackend.entity.Drone::getSn, droneSn));
                    if (drone != null) {
                        drone.setStatus("IDLE"); // 恢复为空闲
                        droneMapper.updateById(drone);
                        log.info("✅ 收到设备 {} 的完工信号，状态已恢复为 IDLE。", droneSn);
                    }
                }
                return; // 状态消息处理完毕，不往下走遥测逻辑了
            }

            // 原有逻辑：处理 telemetry 遥测消息
            JsonNode json = objectMapper.readTree(payload);
            Telemetry t = new Telemetry();
            t.setDroneSn(droneSn);
            t.setLongitude(java.math.BigDecimal.valueOf(json.get("lon").asDouble()));
            t.setLatitude(java.math.BigDecimal.valueOf(json.get("lat").asDouble()));
            t.setAltitude(java.math.BigDecimal.valueOf(json.get("alt").asDouble()));
            t.setWaterPressure(java.math.BigDecimal.valueOf(json.get("pressure").asDouble()));

            telemetryMapper.insert(t);
            redisTemplate.opsForValue().set("telemetry:latest:" + droneSn, payload);
            log.info("收到设备 {} 遥测数据", droneSn);

            // 收到遥测自动设为 WORKING
            com.hantai.cleaningbackend.entity.Drone drone = droneMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.hantai.cleaningbackend.entity.Drone>()
                            .eq(com.hantai.cleaningbackend.entity.Drone::getSn, droneSn));

            if (drone != null && !"WORKING".equals(drone.getStatus())) {
                drone.setStatus("WORKING");
                droneMapper.updateById(drone);
                log.info("设备 {} 状态切换为 WORKING", droneSn);
            }

        } catch (Exception e) {
            log.error("解析 MQTT 数据失败", e);
        }
    }
}