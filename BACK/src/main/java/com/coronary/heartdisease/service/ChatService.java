package com.coronary.heartdisease.service;

import com.coronary.heartdisease.dto.*;
import com.coronary.heartdisease.entity.ChatMessage;
import com.coronary.heartdisease.entity.Conversation;
import com.coronary.heartdisease.repository.ChatMessageRepository;
import com.coronary.heartdisease.repository.ConversationRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.hibernate.exception.SQLGrammarException;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 聊天服务
 * 
 * @author System
 * @version 1.0.0
 */
@Slf4j
@Service
@Transactional
public class ChatService {

    @Autowired
    private ConversationRepository conversationRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${deepseek.api.key}")
    private String deepseekApiKey;

    @Value("${deepseek.api.url:https://api.deepseek.com/v1/chat/completions}")
    private String deepseekApiUrl;

    @Value("${deepseek.api.model:deepseek-chat}")
    private String deepseekModel;

    /**
     * 发送消息
     */
    public ChatMessageResponse sendMessage(String userId, ChatMessageRequest request) {
        try {
            String message = request.getMessage().trim();
            if (message.isEmpty()) {
                throw new IllegalArgumentException("消息内容不能为空");
            }

            String conversationId = request.getConversationId();
            Conversation conversation;

            // 如果没有对话ID，创建新对话
            if (conversationId == null || conversationId.isEmpty()) {
                try {
                    conversation = createNewConversation(userId, message);
                    conversationId = conversation.getId();
                } catch (SQLGrammarException e) {
                    log.error("创建对话失败，可能是数据库表不存在: {}", e.getMessage(), e);
                    throw new RuntimeException("数据库表 conversations 可能不存在，请先执行数据库初始化脚本", e);
                }
            } else {
                // 验证对话是否属于当前用户
                try {
                    conversation = conversationRepository.findByIdAndUserId(conversationId, userId)
                        .orElseThrow(() -> new IllegalArgumentException("对话不存在或无权限访问"));
                } catch (SQLGrammarException e) {
                    log.error("查询对话失败，可能是数据库表不存在: {}", e.getMessage(), e);
                    throw new RuntimeException("数据库表 conversations 可能不存在，请先执行数据库初始化脚本", e);
                }
            }

            // 保存用户消息
            ChatMessage userMessage = new ChatMessage();
            userMessage.setId(generateMessageId());
            userMessage.setConversationId(conversationId);
            userMessage.setRole(ChatMessage.MessageRole.user);
            userMessage.setContent(message);
            try {
                chatMessageRepository.save(userMessage);
            } catch (SQLGrammarException e) {
                log.error("保存用户消息失败，可能是数据库表不存在: {}", e.getMessage(), e);
                throw new RuntimeException("数据库表 chat_messages 可能不存在，请先执行数据库初始化脚本", e);
            }

            // 获取对话历史（用于上下文）
            List<ChatMessage> history;
            try {
                history = chatMessageRepository
                    .findByConversationIdOrderByCreatedAtAsc(conversationId);
            } catch (SQLGrammarException e) {
                log.error("查询聊天消息失败，可能是数据库表不存在: {}", e.getMessage(), e);
                throw new RuntimeException("数据库表 chat_messages 可能不存在，请先执行数据库初始化脚本", e);
            } catch (Exception e) {
                log.error("查询聊天消息失败: {}", e.getMessage(), e);
                throw new RuntimeException("查询聊天消息失败: " + e.getMessage(), e);
            }
            
            // 限制历史消息数量和总长度，避免请求过大
            // 保留最近20条消息，但总长度不超过8000字符
            int maxHistoryMessages = 20;
            int maxTotalLength = 8000;
            int currentLength = 0;
            
            List<ChatMessage> filteredHistory = new ArrayList<>();
            for (int i = Math.max(0, history.size() - maxHistoryMessages); i < history.size(); i++) {
                ChatMessage msg = history.get(i);
                int msgLength = msg.getContent() != null ? msg.getContent().length() : 0;
                if (currentLength + msgLength > maxTotalLength && filteredHistory.size() > 0) {
                    break; // 如果添加这条消息会超过总长度限制，停止添加
                }
                filteredHistory.add(msg);
                currentLength += msgLength;
            }
            history = filteredHistory;

            // 构建 DeepSeek API 请求
            String aiReply = callDeepSeekAPI(history, message);

            // 保存AI回复
            ChatMessage aiMessage = new ChatMessage();
            aiMessage.setId(generateMessageId());
            aiMessage.setConversationId(conversationId);
            aiMessage.setRole(ChatMessage.MessageRole.assistant);
            aiMessage.setContent(aiReply);
            try {
                chatMessageRepository.save(aiMessage);
            } catch (SQLGrammarException e) {
                log.error("保存AI回复失败，可能是数据库表不存在: {}", e.getMessage(), e);
                throw new RuntimeException("数据库表 chat_messages 可能不存在，请先执行数据库初始化脚本", e);
            }

            // 更新对话时间
            conversation.setUpdatedAt(LocalDateTime.now());
            conversationRepository.save(conversation);

            // 返回响应
            ChatMessageResponse response = new ChatMessageResponse();
            response.setReply(aiReply);
            response.setConversationId(conversationId);
            response.setMessageId(aiMessage.getId());

            return response;

        } catch (Exception e) {
            log.error("发送消息失败", e);
            throw new RuntimeException("发送消息失败: " + e.getMessage(), e);
        }
    }

    /**
     * 创建新对话
     */
    public ConversationResponse createConversation(String userId, ConversationRequest request) {
        try {
            Conversation conversation = new Conversation();
            conversation.setId(generateConversationId());
            conversation.setUserId(userId);
            conversation.setTitle(request.getTitle() != null && !request.getTitle().isEmpty() 
                ? request.getTitle() : "新对话");
            
            conversationRepository.save(conversation);

            ConversationResponse response = new ConversationResponse();
            response.setConversationId(conversation.getId());
            response.setTitle(conversation.getTitle());
            response.setCreatedAt(conversation.getCreatedAt());

            return response;
        } catch (Exception e) {
            log.error("创建对话失败", e);
            throw new RuntimeException("创建对话失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取对话历史
     */
    public ConversationDetailResponse getConversationHistory(String userId, String conversationId) {
        try {
            Conversation conversation = conversationRepository.findByIdAndUserId(conversationId, userId)
                .orElseThrow(() -> new IllegalArgumentException("对话不存在或无权限访问"));

            List<ChatMessage> messages = chatMessageRepository
                .findByConversationIdOrderByCreatedAtAsc(conversationId);

            ConversationDetailResponse response = new ConversationDetailResponse();
            response.setConversationId(conversation.getId());
            response.setTitle(conversation.getTitle());
            response.setCreatedAt(conversation.getCreatedAt());
            response.setUpdatedAt(conversation.getUpdatedAt());

            List<ConversationDetailResponse.MessageItem> messageItems = messages.stream()
                .map(msg -> {
                    ConversationDetailResponse.MessageItem item = new ConversationDetailResponse.MessageItem();
                    item.setId(msg.getId());
                    item.setRole(msg.getRole().name());
                    item.setContent(msg.getContent());
                    item.setCreatedAt(msg.getCreatedAt());
                    return item;
                })
                .collect(Collectors.toList());

            response.setMessages(messageItems);

            return response;
        } catch (Exception e) {
            log.error("获取对话历史失败", e);
            throw new RuntimeException("获取对话历史失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取对话列表
     */
    public ConversationListResponse getConversationList(String userId, Integer page, Integer limit) {
        try {
            if (page == null || page < 1) {
                page = 1;
            }
            if (limit == null || limit < 1) {
                limit = 10;
            }

            Pageable pageable = PageRequest.of(page - 1, limit);
            Page<Conversation> conversationPage = conversationRepository
                .findByUserIdOrderByUpdatedAtDesc(userId, pageable);

            List<ConversationListResponse.ConversationItem> items = new ArrayList<>();
            for (Conversation conv : conversationPage.getContent()) {
                ConversationListResponse.ConversationItem item = new ConversationListResponse.ConversationItem();
                item.setConversationId(conv.getId());
                item.setTitle(conv.getTitle());
                item.setCreatedAt(conv.getCreatedAt());
                item.setUpdatedAt(conv.getUpdatedAt());

                // 获取最后一条消息
                List<ChatMessage> lastMessages = chatMessageRepository
                    .findLastMessageByConversationId(conv.getId());
                if (!lastMessages.isEmpty()) {
                    String lastMessageContent = lastMessages.get(0).getContent();
                    item.setLastMessage(lastMessageContent.length() > 50 
                        ? lastMessageContent.substring(0, 50) + "..." 
                        : lastMessageContent);
                }

                // 获取消息数量
                long messageCount = chatMessageRepository.countByConversationId(conv.getId());
                item.setMessageCount(messageCount);

                items.add(item);
            }

            ConversationListResponse response = new ConversationListResponse();
            response.setConversations(items);
            response.setTotal(conversationPage.getTotalElements());
            response.setPage(page);
            response.setLimit(limit);

            return response;
        } catch (Exception e) {
            log.error("获取对话列表失败", e);
            throw new RuntimeException("获取对话列表失败: " + e.getMessage(), e);
        }
    }

    /**
     * 调用 DeepSeek API
     */
    private String callDeepSeekAPI(List<ChatMessage> history, String userMessage) {
        try {
            // 构建系统提示词
            String systemPrompt = "你是一位专业的健康助手，专门帮助用户解答关于冠心病、心脑血管健康等相关问题。请用专业、易懂的语言回答用户的问题。如果问题与健康无关，请礼貌地引导用户询问健康相关问题。";

            // 构建消息列表
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", systemPrompt));

            // 添加历史消息
            for (ChatMessage msg : history) {
                messages.add(Map.of("role", msg.getRole().name(), "content", msg.getContent()));
            }

            // 添加当前用户消息
            messages.add(Map.of("role", "user", "content", userMessage));

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", deepseekModel);
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);
            // 增加 max_tokens 以支持更长的回复（DeepSeek 支持最大 4096）
            requestBody.put("max_tokens", 4096);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(deepseekApiKey);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

            // 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                deepseekApiUrl,
                HttpMethod.POST,
                requestEntity,
                String.class
            );

            // 解析响应
            if (response.getStatusCode() != HttpStatus.OK) {
                log.error("DeepSeek API 返回错误状态码: {}", response.getStatusCode());
                throw new RuntimeException("DeepSeek API 返回错误状态码: " + response.getStatusCode());
            }

            String responseBody = response.getBody();
            if (responseBody == null || responseBody.isEmpty()) {
                throw new RuntimeException("DeepSeek API 返回空响应");
            }

            log.debug("DeepSeek API 响应: {}", responseBody);

            JsonNode responseJson = objectMapper.readTree(responseBody);
            
            // 检查是否有错误
            if (responseJson.has("error")) {
                String errorMessage = responseJson.path("error").path("message").asText("未知错误");
                String errorType = responseJson.path("error").path("type").asText("");
                log.error("DeepSeek API 返回错误: {} - {}", errorType, errorMessage);
                throw new RuntimeException("DeepSeek API 错误: " + errorMessage);
            }

            // 解析回复内容
            JsonNode choices = responseJson.path("choices");
            if (choices.isMissingNode() || !choices.isArray() || choices.size() == 0) {
                log.error("DeepSeek API 响应格式错误: choices 不存在或为空");
                throw new RuntimeException("DeepSeek API 响应格式错误: choices 不存在或为空");
            }

            String aiReply = choices.get(0).path("message").path("content").asText();

            if (aiReply == null || aiReply.isEmpty()) {
                log.error("DeepSeek API 返回空回复内容");
                throw new RuntimeException("DeepSeek API 返回空回复");
            }

            log.debug("DeepSeek API 回复: {}", aiReply);
            return aiReply;

        } catch (org.springframework.web.client.HttpClientErrorException e) {
            log.error("调用 DeepSeek API HTTP 错误: {} - {}", e.getStatusCode(), e.getResponseBodyAsString(), e);
            if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                throw new RuntimeException("DeepSeek API 认证失败，请检查 API Key");
            } else if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                throw new RuntimeException("DeepSeek API 请求频率过高，请稍后再试");
            } else {
                throw new RuntimeException("DeepSeek API HTTP 错误: " + e.getStatusCode() + " - " + e.getMessage());
            }
        } catch (org.springframework.web.client.ResourceAccessException e) {
            log.error("调用 DeepSeek API 网络错误: {}", e.getMessage(), e);
            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.contains("timeout")) {
                throw new RuntimeException("请求超时，DeepSeek API 响应时间过长，请稍后再试");
            } else if (errorMsg != null && errorMsg.contains("Connection refused")) {
                throw new RuntimeException("无法连接到 DeepSeek API，请检查网络连接");
            } else {
                throw new RuntimeException("网络连接失败: " + (errorMsg != null ? errorMsg : "未知错误") + "，请稍后再试");
            }
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            log.error("解析 DeepSeek API 响应失败", e);
            throw new RuntimeException("解析 AI 响应失败: " + e.getMessage());
        } catch (Exception e) {
            log.error("调用 DeepSeek API 失败", e);
            throw new RuntimeException("AI服务暂时不可用，请稍后再试: " + e.getMessage());
        }
    }

    /**
     * 创建新对话（内部方法）
     */
    private Conversation createNewConversation(String userId, String firstMessage) {
        Conversation conversation = new Conversation();
        conversation.setId(generateConversationId());
        conversation.setUserId(userId);
        
        // 生成对话标题（取用户消息的前30个字符）
        String title = firstMessage.length() > 30 
            ? firstMessage.substring(0, 30) + "..." 
            : firstMessage;
        conversation.setTitle(title);
        
        conversationRepository.save(conversation);
        return conversation;
    }

    /**
     * 生成对话ID
     */
    private String generateConversationId() {
        return "conv_" + UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 生成消息ID
     */
    private String generateMessageId() {
        return "msg_" + UUID.randomUUID().toString().replace("-", "");
    }
}

