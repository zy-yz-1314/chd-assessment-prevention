package com.coronary.heartdisease.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 对话详情响应DTO
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class ConversationDetailResponse {
    private String conversationId;
    private String title;
    private List<MessageItem> messages;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    public static class MessageItem {
        private String id;
        private String role;
        private String content;
        private LocalDateTime createdAt;
    }
}

