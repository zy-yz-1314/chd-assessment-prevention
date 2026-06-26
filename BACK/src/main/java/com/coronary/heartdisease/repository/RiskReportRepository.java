package com.coronary.heartdisease.repository;

import com.coronary.heartdisease.entity.RiskReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 风险评估报告数据访问层
 * 
 * @author System
 * @version 1.0.0
 */
@Repository
public interface RiskReportRepository extends JpaRepository<RiskReport, String> {

    /**
     * 根据问卷ID查找风险报告
     */
    Optional<RiskReport> findByQuestionnaireId(String questionnaireId);

    /**
     * 根据问卷ID删除风险报告
     */
    void deleteByQuestionnaireId(String questionnaireId);

    /**
     * 检查问卷是否已有风险报告
     */
    boolean existsByQuestionnaireId(String questionnaireId);

    /**
     * 根据用户ID查询所有报告（通过关联查询问卷表）
     */
    @Query("SELECT rr FROM RiskReport rr " +
           "JOIN Questionnaire q ON rr.questionnaireId = q.id " +
           "WHERE q.userId = :userId " +
           "ORDER BY q.createdAt DESC")
    Page<RiskReport> findByUserIdOrderByCreatedAtDesc(@Param("userId") String userId, Pageable pageable);

    /**
     * 查询用户最近一次报告
     */
    @Query("SELECT rr FROM RiskReport rr " +
           "JOIN Questionnaire q ON rr.questionnaireId = q.id " +
           "WHERE q.userId = :userId " +
           "ORDER BY q.createdAt DESC")
    List<RiskReport> findLatestByUserId(@Param("userId") String userId, Pageable pageable);

    /**
     * 查询用户最近两次报告（用于趋势对比）
     */
    @Query("SELECT rr FROM RiskReport rr " +
           "JOIN Questionnaire q ON rr.questionnaireId = q.id " +
           "WHERE q.userId = :userId " +
           "ORDER BY q.createdAt DESC")
    List<RiskReport> findLatestTwoByUserId(@Param("userId") String userId, Pageable pageable);

    /**
     * 统计用户报告数量
     */
    @Query("SELECT COUNT(rr) FROM RiskReport rr " +
           "JOIN Questionnaire q ON rr.questionnaireId = q.id " +
           "WHERE q.userId = :userId")
    long countByUserId(@Param("userId") String userId);
}

