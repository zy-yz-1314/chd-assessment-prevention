package com.coronary.heartdisease.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Map;

/**
 * 发送消息请求DTO
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class ChatMessageRequest {

    @NotBlank(message = "消息内容不能为空")
    private String message;

    private String conversationId;

    private Map<String, Object> context;
}

