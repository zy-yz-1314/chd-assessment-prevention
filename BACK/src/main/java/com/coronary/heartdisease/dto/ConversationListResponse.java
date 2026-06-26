package com.coronary.heartdisease.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 对话列表响应DTO
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class ConversationListResponse {
    private List<ConversationItem> conversations;
    private Long total;
    private Integer page;
    private Integer limit;

    @Data
    public static class ConversationItem {
        private String conversationId;
        private String title;
        private String lastMessage;
        private Long messageCount;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}

