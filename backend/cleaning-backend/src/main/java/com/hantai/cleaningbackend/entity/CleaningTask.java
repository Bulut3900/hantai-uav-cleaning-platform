package com.hantai.cleaningbackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("cleaning_task")
public class CleaningTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String clientName;
    private String buildingName;
    private String buildingAddress;
    private String cleanType;
    private BigDecimal areaSqm;
    private String status;
    private LocalDate scheduledDate;
    private String pilotName;
    private String droneSn;
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}