package com.coronary.heartdisease.controller;

import com.coronary.heartdisease.common.Result;
import com.coronary.heartdisease.dto.*;
import com.coronary.heartdisease.service.ChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 聊天控制器
 * 
 * @author System
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/chat")
@Validated
public class ChatController {

    @Autowired
    private ChatService chatService;

    /**
     * 发送消息
     */
    @PostMapping("/message")
    public Result<ChatMessageResponse> sendMessage(
            @Valid @RequestBody ChatMessageRequest request,
            HttpServletRequest httpRequest) {
        try {
            String userId = getUserId(httpRequest);
            ChatMessageResponse response = chatService.sendMessage(userId, request);
            return Result.success("操作成功", response);
        } catch (Exception e) {
            log.error("发送消息失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 创建新对话
     */
    @PostMapping("/conversation")
    public Result<ConversationResponse> createConversation(
            @RequestBody ConversationRequest request,
            HttpServletRequest httpRequest) {
        try {
            String userId = getUserId(httpRequest);
            ConversationResponse response = chatService.createConversation(userId, request);
            return Result.success("操作成功", response);
        } catch (Exception e) {
            log.error("创建对话失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取对话历史
     */
    @GetMapping("/conversation/{conversationId}")
    public Result<ConversationDetailResponse> getConversationHistory(
            @PathVariable String conversationId,
            HttpServletRequest httpRequest) {
        try {
            String userId = getUserId(httpRequest);
            ConversationDetailResponse response = chatService.getConversationHistory(userId, conversationId);
            return Result.success("操作成功", response);
        } catch (Exception e) {
            log.error("获取对话历史失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取对话列表
     */
    @GetMapping("/conversations")
    public Result<ConversationListResponse> getConversationList(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer limit,
            HttpServletRequest httpRequest) {
        try {
            String userId = getUserId(httpRequest);
            ConversationListResponse response = chatService.getConversationList(userId, page, limit);
            return Result.success("操作成功", response);
        } catch (Exception e) {
            log.error("获取对话列表失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 从请求头获取用户ID
     */
    private String getUserId(HttpServletRequest request) {
        String userId = request.getHeader("X-User-Id");
        if (userId == null || userId.trim().isEmpty()) {
            // 如果没有提供用户ID，尝试从 JWT token 中获取
            // 这里可以根据实际需求调整
            throw new IllegalArgumentException("用户ID不能为空");
        }
        return userId;
    }
}

