package com.hantai.cleaningbackend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.hantai.cleaningbackend.mapper")
public class CleaningBackendApplication {
    public static void main(String[] args) {
        SpringApplication.run(CleaningBackendApplication.class, args);
    }
}