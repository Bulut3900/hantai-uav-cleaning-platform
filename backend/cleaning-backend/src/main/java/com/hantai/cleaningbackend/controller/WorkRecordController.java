package com.hantai.cleaningbackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hantai.cleaningbackend.common.Result;
import com.hantai.cleaningbackend.entity.CleaningTask;
import com.hantai.cleaningbackend.entity.WorkRecord;
import com.hantai.cleaningbackend.mapper.CleaningTaskMapper;
import com.hantai.cleaningbackend.mapper.WorkRecordMapper;
import com.hantai.cleaningbackend.service.AiInferenceGateway;
import jakarta.annotation.Resource;
import com.hantai.cleaningbackend.service.WorkRecordAsyncService;
import com.hantai.cleaningbackend.service.AiInferenceGateway;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import com.hantai.cleaningbackend.entity.Drone;
import com.hantai.cleaningbackend.mapper.DroneMapper;

import java.util.List;

@RestController
@RequestMapping("/api/work-record")
public class WorkRecordController {

    @Resource
    private WorkRecordMapper recordMapper;

    @Resource
    private CleaningTaskMapper taskMapper;

    @Resource
    private AiInferenceGateway aiInferenceGateway;

    @Resource
    private WorkRecordAsyncService asyncService; // 注入异步服务

    // 在 WorkRecordController 中注入 DroneMapper
    @Resource
    private com.hantai.cleaningbackend.mapper.DroneMapper droneMapper;

    @PostMapping("/complete")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> completeTask(@RequestBody WorkRecord record) {
        WorkRecord existing = recordMapper.selectById(record.getId());
        if (existing == null) return Result.fail("作业记录不存在");

        // 1. 保存作业数据
        existing.setDroneSn(record.getDroneSn());
        existing.setAreaCleaned(record.getAreaCleaned());
        existing.setDurationMin(record.getDurationMin());
        existing.setWaterPressure(record.getWaterPressure());
        existing.setIssues(record.getIssues());
        recordMapper.updateById(existing);

        // 2. 更新设备累计飞行时长 (把分钟换算成小时)
        Drone drone = droneMapper.selectOne(new LambdaQueryWrapper<Drone>().eq(Drone::getSn, record.getDroneSn()));
        if (drone != null) {
            double addHours = record.getDurationMin() / 60.0;
            drone.setTotalFlightHours(drone.getTotalFlightHours().add(java.math.BigDecimal.valueOf(addHours)));
            drone.setStatus("IDLE"); // 结单后设备恢复空闲
            droneMapper.updateById(drone);
        }

        // 3. 任务状态改为已完成
        CleaningTask task = new CleaningTask();
        task.setId(existing.getTaskId());
        task.setStatus("DONE");
        taskMapper.updateById(task);

        // 4. 异步 AI 分析
        asyncService.processAiAnalysisAsync(existing.getId());

        return Result.ok();
    }

    @GetMapping("/list")
    public Result<List<WorkRecord>> list() {
        List<WorkRecord> list = recordMapper.selectList(
                new LambdaQueryWrapper<WorkRecord>()
                        .orderByDesc(WorkRecord::getCreatedAt));
        return Result.ok(list);
    }

    @PostMapping("/{id}/analyze")
    public Result<String> analyze(@PathVariable Long id) {
        WorkRecord record = recordMapper.selectById(id);
        if (record == null) return Result.fail("记录不存在");
        if (record.getAreaCleaned() == null || record.getDurationMin() == null) {
            return Result.fail("该记录尚未录入实际数据，无法分析");
        }
        String info = String.format(
                "清洗面积 %s ㎡，用时 %d 分钟，水压 %s MPa，异常情况：%s",
                record.getAreaCleaned(),
                record.getDurationMin(),
                record.getWaterPressure(),
                record.getIssues() == null ? "无" : record.getIssues()
        );
        String analysisJson = aiInferenceGateway.analyzeWorkRecord(info);
        record.setAiAnalysis(analysisJson);
        recordMapper.updateById(record);
        return Result.ok(analysisJson);
    }
}