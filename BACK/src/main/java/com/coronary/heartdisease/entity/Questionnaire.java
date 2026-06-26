package com.coronary.heartdisease.entity;

import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 问卷实体类
 * 
 * @author System
 * @version 1.0.0
 */
@Data
@Entity
@Table(name = "questionnaires")
public class Questionnaire {

    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid2")
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "user_id", length = 36, nullable = false)
    private String userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private Type type;

    @Column(name = "basic_info", columnDefinition = "JSON", nullable = false)
    private String basicInfo;

    @Column(name = "male_specific", columnDefinition = "JSON")
    private String maleSpecific;

    @Column(name = "female_specific", columnDefinition = "JSON")
    private String femaleSpecific;

    @Column(name = "hypertension", columnDefinition = "JSON")
    private String hypertension;

    @Column(name = "other_conditions", columnDefinition = "JSON")
    private String otherConditions;

    @Column(name = "lifestyle", columnDefinition = "JSON")
    private String lifestyle;

    // 新增字段
    @Column(name = "diet", columnDefinition = "JSON")
    private String diet;

    @Column(name = "exercise", columnDefinition = "JSON")
    private String exercise;

    @Column(name = "sleep", columnDefinition = "JSON")
    private String sleep;

    @Column(name = "occupation", columnDefinition = "JSON")
    private String occupation;

    @Column(name = "smoking", columnDefinition = "JSON")
    private String smoking;

    @Column(name = "drinking", columnDefinition = "JSON")
    private String drinking;

    @Column(name = "stress", columnDefinition = "JSON")
    private String stress;

    @Column(name = "weight", columnDefinition = "JSON")
    private String weight;

    // 实验室检查指标（基于表格数据的关键指标）
    @Column(name = "lab_tests", columnDefinition = "JSON")
    private String labTests;

    // 冠状动脉病变信息（基于表格数据的关键指标）
    @Column(name = "coronary_lesion", columnDefinition = "JSON")
    private String coronaryLesion;

    @Column(name = "target_info", columnDefinition = "JSON")
    private String targetInfo;

    @Column(name = "risk_score")
    private Integer riskScore;

    @Column(name = "risk_level", length = 20)
    private String riskLevel;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /**
     * 问卷类型枚举
     */
    public enum Type {
        self, other
    }
}
