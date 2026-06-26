package com.coronary.heartdisease.config;

import org.springframework.context.annotation.Configuration;

/**
 * Web配置
 * 
 * @author System
 * @version 1.0.0
 */
@Configuration
public class WebConfig {

    // CORS配置已移至SecurityConfig，避免配置冲突
    // 当Spring Security启用时，SecurityConfig的CORS配置会生效
}
