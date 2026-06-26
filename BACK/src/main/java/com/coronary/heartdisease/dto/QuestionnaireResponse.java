package com.coronary.heartdisease.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 问卷提交响应DTO
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class QuestionnaireResponse {

    private String questionnaireId;
    private Integer riskScore;
    private String riskLevel;
    private List<Recommendation> recommendations;
    private LocalDate nextAssessmentDate;

    /**
     * 建议信息
     */
    @Data
    public static class Recommendation {
        private String category;
        private String title;
        private String description;
        private String priority;
    }
}
