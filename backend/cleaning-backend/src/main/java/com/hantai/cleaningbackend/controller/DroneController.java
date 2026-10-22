package com.hantai.cleaningbackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hantai.cleaningbackend.common.Result;
import com.hantai.cleaningbackend.entity.Drone;
import com.hantai.cleaningbackend.mapper.DroneMapper;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/drone")
public class DroneController {

    @Resource
    private DroneMapper droneMapper;

    @GetMapping("/list")
    public Result<List<Drone>> list() {
        return Result.ok(droneMapper.selectList(
                new LambdaQueryWrapper<Drone>().orderByAsc(Drone::getSn)));
    }

    @PostMapping
    public Result<Drone> add(@RequestBody Drone drone) {
        drone.setStatus("IDLE");
        if (drone.getTotalFlightHours() == null) {
            drone.setTotalFlightHours(new java.math.BigDecimal("0"));
        }
        droneMapper.insert(drone);
        return Result.ok(drone);
    }


    @Resource
    private com.hantai.cleaningbackend.mapper.WorkRecordMapper workRecordMapper;

    @Resource
    private com.hantai.cleaningbackend.service.AiInferenceGateway aiInferenceGateway;

    @PostMapping("/{id}/analyze")
    public Result<String> analyzeDrone(@PathVariable Long id) {
        com.hantai.cleaningbackend.entity.Drone drone = droneMapper.selectById(id);
        if (drone == null) return Result.fail("设备不存在");

        // 查出该设备的历史作业记录，看有没有异常
        java.util.List<com.hantai.cleaningbackend.entity.WorkRecord> records = workRecordMapper.selectList(
                new LambdaQueryWrapper<com.hantai.cleaningbackend.entity.WorkRecord>()
                        .eq(com.hantai.cleaningbackend.entity.WorkRecord::getDroneSn, drone.getSn())
                        .isNotNull(com.hantai.cleaningbackend.entity.WorkRecord::getIssues)
                        .ne(com.hantai.cleaningbackend.entity.WorkRecord::getIssues, "无")
        );

        StringBuilder historyInfo = new StringBuilder();
        historyInfo.append(String.format("设备编号: %s, 型号: %s, 累计飞行: %s 小时。\n",
                drone.getSn(), drone.getModel(), drone.getTotalFlightHours()));

        if (records.isEmpty()) {
            historyInfo.append("近期作业记录无异常。");
        } else {
            historyInfo.append("近期作业异常记录如下：\n");
            for (com.hantai.cleaningbackend.entity.WorkRecord r : records) {
                historyInfo.append("- ").append(r.getIssues()).append("\n");
            }
        }



        // 因为 AiInferenceGateway 接口只有 analyzeWorkRecord，我们暂时借用一下，或者你可以扩展接口
        // 为了让代码直接能跑，我们直接用 ChatClient（如果你在 AiInferenceGateway 里加了方法也可以）
        // 这里假设你用的是之前的 aiInferenceGateway.analyzeWorkRecord()
        String result = aiInferenceGateway.analyzeDroneHealth(historyInfo.toString());
        return Result.ok(result);
    }
}