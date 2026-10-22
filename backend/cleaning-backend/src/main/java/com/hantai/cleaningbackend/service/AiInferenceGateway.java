package com.hantai.cleaningbackend.service;

public interface AiInferenceGateway {
    String analyzeWorkRecord(String recordInfo);

    /**
     * 分析设备健康状态
     * @param droneInfo 设备历史数据
     * @return JSON格式的健康报告
     */
    String analyzeDroneHealth(String droneInfo);

}