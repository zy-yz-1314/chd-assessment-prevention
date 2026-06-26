package com.coronary.heartdisease;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 冠心病检测与预防系统后端应用启动类
 * 
 * @author System
 * @version 1.0.0
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
public class CoronaryHeartDiseaseApplication {

    public static void main(String[] args) {
        SpringApplication.run(CoronaryHeartDiseaseApplication.class, args);
    }
}
