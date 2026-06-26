package com.coronary.heartdisease.repository;

import com.coronary.heartdisease.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 聊天消息数据访问层
 * 
 * @author System
 * @version 1.0.0
 */
@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, String> {

    /**
     * 根据对话ID查找消息列表（按创建时间正序）
     */
    List<ChatMessage> findByConversationIdOrderByCreatedAtAsc(String conversationId);

    /**
     * 根据对话ID查找最近N条消息（按创建时间正序）
     */
    @Query("SELECT m FROM ChatMessage m WHERE m.conversationId = :conversationId ORDER BY m.createdAt ASC")
    List<ChatMessage> findRecentMessagesByConversationId(@Param("conversationId") String conversationId);

    /**
     * 根据对话ID查找最后一条消息
     */
    @Query("SELECT m FROM ChatMessage m WHERE m.conversationId = :conversationId ORDER BY m.createdAt DESC")
    List<ChatMessage> findLastMessageByConversationId(@Param("conversationId") String conversationId);

    /**
     * 根据对话ID统计消息数量
     */
    long countByConversationId(String conversationId);
}

