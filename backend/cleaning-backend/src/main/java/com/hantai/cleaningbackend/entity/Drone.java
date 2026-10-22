package com.hantai.cleaningbackend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("drone")
public class Drone {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String sn;
    private String model;
    private String status;
    private BigDecimal totalFlightHours;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}