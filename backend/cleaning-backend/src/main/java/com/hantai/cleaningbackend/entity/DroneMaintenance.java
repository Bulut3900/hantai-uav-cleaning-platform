package com.hantai.cleaningbackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("drone_maintenance")
public class DroneMaintenance {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String droneSn;
    private String maintenanceType;
    private String description;
    private BigDecimal cost;
    private LocalDateTime performedAt;
    private LocalDateTime createdAt;
}