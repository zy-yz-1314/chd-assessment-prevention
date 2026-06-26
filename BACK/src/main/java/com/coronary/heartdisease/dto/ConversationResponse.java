package com.coronary.heartdisease.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 对话响应DTO
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class ConversationResponse {
    private String conversationId;
    private String title;
    private LocalDateTime createdAt;
}

