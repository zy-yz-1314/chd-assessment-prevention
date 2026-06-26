package com.coronary.heartdisease.repository;

import com.coronary.heartdisease.entity.Conversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 对话数据访问层
 * 
 * @author System
 * @version 1.0.0
 */
@Repository
public interface ConversationRepository extends JpaRepository<Conversation, String> {

    /**
     * 根据用户ID查找对话列表（按更新时间倒序）
     */
    Page<Conversation> findByUserIdOrderByUpdatedAtDesc(String userId, Pageable pageable);

    /**
     * 根据用户ID和对话ID查找对话
     */
    Optional<Conversation> findByIdAndUserId(String id, String userId);

    /**
     * 根据用户ID查找所有对话
     */
    List<Conversation> findByUserIdOrderByUpdatedAtDesc(String userId);
}

