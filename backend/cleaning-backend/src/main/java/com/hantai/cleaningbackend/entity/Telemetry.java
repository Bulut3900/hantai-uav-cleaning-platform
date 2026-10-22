package com.hantai.cleaningbackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("telemetry")
public class Telemetry {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String droneSn;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private BigDecimal altitude;
    private BigDecimal waterPressure;
    private LocalDateTime createdAt;
}