package com.hantai.cleaningbackend.service;

import com.hantai.cleaningbackend.entity.WorkRecord;
import com.hantai.cleaningbackend.mapper.WorkRecordMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class WorkRecordAsyncService {

    @Resource
    private WorkRecordMapper recordMapper;

    @Resource
    private AiInferenceGateway aiInferenceGateway;

    /**
     * 异步执行 AI 分析并回写数据库
     */
    @Async
    public void processAiAnalysisAsync(Long recordId) {
        try {
            // 为了让主线程的数据库事务提交后再读取，稍微休眠 100 毫秒
            // （如果这里读不到最新数据，可以加 Thread.sleep(100) 兜底）
            Thread.sleep(100);

            WorkRecord record = recordMapper.selectById(recordId);
            if (record == null || record.getAreaCleaned() == null) return;

            String info = String.format(
                    "清洗面积 %s ㎡，用时 %d 分钟，水压 %s MPa，异常情况：%s",
                    record.getAreaCleaned(),
                    record.getDurationMin(),
                    record.getWaterPressure(),
                    record.getIssues() == null ? "无" : record.getIssues()
            );

            // 调用大模型（这里如果挂了，有 try-catch 兜底，不会影响主业务）
            String analysisJson = aiInferenceGateway.analyzeWorkRecord(info);

            // 回写结果
            record.setAiAnalysis(analysisJson);
            recordMapper.updateById(record);
            log.info("异步 AI 分析完成，记录ID: {}", recordId);

        } catch (Exception e) {
            log.error("异步 AI 分析失败，记录ID: " + recordId, e);
        }
    }
}