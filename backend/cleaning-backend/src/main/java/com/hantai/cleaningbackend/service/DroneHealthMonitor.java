package com.hantai.cleaningbackend.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hantai.cleaningbackend.entity.Drone;
import com.hantai.cleaningbackend.entity.Telemetry;
import com.hantai.cleaningbackend.mapper.DroneMapper;
import com.hantai.cleaningbackend.mapper.TelemetryMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class DroneHealthMonitor {

    @Resource
    private DroneMapper droneMapper;

    @Resource
    private TelemetryMapper telemetryMapper;

    @Scheduled(fixedRate = 5000)
    public void checkDroneStatus() {
        // 核心修改：我们只查“作业中 (WORKING)”的设备！
        // 因为处于 IDLE 的设备本来就不发数据，不需要监控。
        var workingDrones = droneMapper.selectList(
                new LambdaQueryWrapper<Drone>().eq(Drone::getStatus, "WORKING"));

        for (Drone drone : workingDrones) {
            Telemetry lastData = telemetryMapper.selectOne(
                    new LambdaQueryWrapper<Telemetry>()
                            .eq(Telemetry::getDroneSn, drone.getSn())
                            .orderByDesc(Telemetry::getCreatedAt)
                            .last("LIMIT 1"));

            // 如果正在作业，但超过 10 秒没回传数据
            if (lastData != null && lastData.getCreatedAt().plusSeconds(10).isBefore(LocalDateTime.now())) {
                drone.setStatus("OFFLINE");
                droneMapper.updateById(drone);
                // 这里用 error 级别，在真实系统里可以触发短信/钉钉告警
                log.error("⚠️ 紧急告警：作业中的设备 {} 失去通讯超过 10 秒！", drone.getSn());
            }
        }
    }
}