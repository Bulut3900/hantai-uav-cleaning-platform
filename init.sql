-- 强制设置客户端字符集为 utf8mb4
SET NAMES utf8mb4;

-- 1. 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS han_tai_cleaning DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 2. 切换到该数据库
USE han_tai_cleaning;

-- 3. 清洗任务表
CREATE TABLE IF NOT EXISTS cleaning_task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  client_name VARCHAR(100) NOT NULL COMMENT '客户名称',
  building_name VARCHAR(200) NOT NULL COMMENT '楼宇名称',
  building_address VARCHAR(300) COMMENT '地址',
  clean_type VARCHAR(50) COMMENT '幕墙/光伏/风机/高塔',
  area_sqm DECIMAL(10,2) COMMENT '预估面积',
  status VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING/ASSIGNED/IN_PROGRESS/DONE/ACCEPTED',
  scheduled_date DATE,
  pilot_name VARCHAR(50) COMMENT '操作员',
  drone_sn VARCHAR(50) COMMENT '设备编号',
  remark TEXT,
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 4. 作业记录表
CREATE TABLE IF NOT EXISTS work_record (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  task_id BIGINT NOT NULL,
  drone_sn VARCHAR(50),
  start_time DATETIME,
  end_time DATETIME,
  area_cleaned DECIMAL(10,2) COMMENT '实际清洗面积',
  water_pressure DECIMAL(5,2) COMMENT '水压 MPa',
  duration_min INT COMMENT '作业时长(分钟)',
  issues TEXT COMMENT '异常情况',
  photos_url TEXT COMMENT '作业前后照片URL',
  ai_analysis JSON COMMENT 'AI分析结果',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (task_id) REFERENCES cleaning_task(id)
) ENGINE=InnoDB;

-- 5. 设备台账表
CREATE TABLE IF NOT EXISTS drone (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  sn VARCHAR(50) NOT NULL UNIQUE COMMENT '设备编号',
  model VARCHAR(50) NOT NULL COMMENT '型号',
  status VARCHAR(20) DEFAULT 'IDLE' COMMENT '状态: IDLE空闲, WORKING作业中, MAINTENANCE维保中, OFFLINE断联',
  total_flight_hours DECIMAL(10,2) DEFAULT 0 COMMENT '累计飞行小时数',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 6. 实时遥测数据表
CREATE TABLE IF NOT EXISTS telemetry (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  drone_sn VARCHAR(50) NOT NULL COMMENT '设备编号',
  longitude DECIMAL(10,6) COMMENT '经度',
  latitude DECIMAL(10,6) COMMENT '纬度',
  altitude DECIMAL(10,2) COMMENT '高度(米)',
  water_pressure DECIMAL(5,2) COMMENT '实时水压',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 7. 初始化两台无人机设备数据
INSERT INTO drone (sn, model, status, total_flight_hours) VALUES 
('D15R-001', '九思 D15R', 'IDLE', 10.0),
('D15R-002', '九思 D15R', 'IDLE', 25.5),
('D15R-003', '九思 D15R', 'IDLE', 110);