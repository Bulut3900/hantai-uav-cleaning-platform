package com.hantai.cleaningbackend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.hantai.cleaningbackend.common.Result;
import com.hantai.cleaningbackend.entity.CleaningTask;
import com.hantai.cleaningbackend.entity.WorkRecord;
import com.hantai.cleaningbackend.mapper.CleaningTaskMapper;
import com.hantai.cleaningbackend.mapper.WorkRecordMapper;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/task")
public class CleaningTaskController {

    @Resource
    private CleaningTaskMapper taskMapper;

    @Resource
    private WorkRecordMapper recordMapper;

    @PostMapping
    public Result<CleaningTask> create(@RequestBody CleaningTask task) {
        task.setStatus("PENDING");
        taskMapper.insert(task);

        // 联动：任务建好后，自动生成一条对应的空白作业单
        WorkRecord record = new WorkRecord();
        record.setTaskId(task.getId());
        record.setDroneSn(task.getDroneSn() == null ? "待定" : task.getDroneSn());
        recordMapper.insert(record);

        return Result.ok(task);
    }

    @GetMapping("/list")
    public Result<List<CleaningTask>> list() {
        List<CleaningTask> list = taskMapper.selectList(
                new LambdaQueryWrapper<CleaningTask>().orderByDesc(CleaningTask::getCreatedAt));

        // 联动：借用 remark 字段，把预创建的 recordId 传给前端，方便前端直接更新
        for (CleaningTask task : list) {
            WorkRecord record = recordMapper.selectOne(
                    new LambdaQueryWrapper<WorkRecord>().eq(WorkRecord::getTaskId, task.getId()));
            if (record != null) {
                task.setRemark(String.valueOf(record.getId()));
            }
        }
        return Result.ok(list);
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        CleaningTask task = new CleaningTask();
        task.setId(id);
        task.setStatus(status);
        taskMapper.updateById(task);
        return Result.ok();
    }

    @GetMapping("/stats")
    public Result<Map<String, Long>> getStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalTasks", taskMapper.selectCount(null));
        stats.put("inProgress", taskMapper.selectCount(
                new LambdaQueryWrapper<CleaningTask>().eq(CleaningTask::getStatus, "IN_PROGRESS")));
        stats.put("completed", taskMapper.selectCount(
                new LambdaQueryWrapper<CleaningTask>().eq(CleaningTask::getStatus, "DONE")));
        return Result.ok(stats);
    }
}