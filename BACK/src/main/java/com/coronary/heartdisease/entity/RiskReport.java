package com.coronary.heartdisease.entity;

import lombok.Data;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 风险评估报告实体类
 * 
 * @author System
 * @version 1.0.0
 */
@Data
@Entity
@Table(name = "risk_reports")
public class RiskReport {

    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "uuid2")
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "questionnaire_id", length = 36, nullable = false, unique = true)
    private String questionnaireId;

    @Column(name = "overall_risk", columnDefinition = "JSON", nullable = false)
    private String overallRisk;

    @Column(name = "risk_factors", columnDefinition = "JSON", nullable = false)
    private String riskFactors;

    @Column(name = "recommendations", columnDefinition = "JSON", nullable = false)
    private String recommendations;

    @Column(name = "comparison", columnDefinition = "JSON")
    private String comparison;

    @Column(name = "trends", columnDefinition = "JSON")
    private String trends;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

