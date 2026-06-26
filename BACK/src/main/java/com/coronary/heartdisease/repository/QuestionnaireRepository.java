package com.coronary.heartdisease.repository;

import com.coronary.heartdisease.entity.Questionnaire;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 问卷数据访问层
 * 
 * @author System
 * @version 1.0.0
 */
@Repository
public interface QuestionnaireRepository extends JpaRepository<Questionnaire, String> {

    /**
     * 根据用户ID查找问卷列表
     */
    Page<Questionnaire> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);

    /**
     * 根据用户ID和类型查找问卷列表
     */
    Page<Questionnaire> findByUserIdAndTypeOrderByCreatedAtDesc(String userId, Questionnaire.Type type, Pageable pageable);

    /**
     * 根据用户ID查找最新问卷
     */
    @Query("SELECT q FROM Questionnaire q WHERE q.userId = :userId ORDER BY q.createdAt DESC")
    List<Questionnaire> findLatestByUserId(@Param("userId") String userId, Pageable pageable);

    /**
     * 统计用户问卷数量
     */
    long countByUserId(String userId);

    /**
     * 计算用户平均风险分数
     */
    @Query("SELECT AVG(q.riskScore) FROM Questionnaire q WHERE q.userId = :userId AND q.riskScore IS NOT NULL")
    Double calculateAverageRiskScoreByUserId(@Param("userId") String userId);
}
