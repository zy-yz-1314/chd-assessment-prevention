package com.coronary.heartdisease.dto;

import lombok.Data;

/**
 * 发送消息响应DTO
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class ChatMessageResponse {
    private String reply;
    private String conversationId;
    private String messageId;
}

