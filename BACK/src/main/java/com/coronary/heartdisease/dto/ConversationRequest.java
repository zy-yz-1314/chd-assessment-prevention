package com.coronary.heartdisease.dto;

import lombok.Data;

import java.util.Map;

/**
 * 创建对话请求DTO
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class ConversationRequest {
    private String title;
    private Map<String, Object> context;
}

