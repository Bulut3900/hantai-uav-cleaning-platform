package com.hantai.cleaningbackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("work_record")
public class WorkRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private String droneSn;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal areaCleaned;
    private BigDecimal waterPressure;
    private Integer durationMin;
    private String issues;
    private String photosUrl;
    private String aiAnalysis;
    private LocalDateTime createdAt;
}