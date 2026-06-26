package com.coronary.heartdisease.service;

import com.coronary.heartdisease.dto.QuestionnaireRequest;
import com.coronary.heartdisease.dto.QuestionnaireResponse;
import com.coronary.heartdisease.entity.Questionnaire;
import com.coronary.heartdisease.repository.QuestionnaireRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 问卷服务
 * 
 * @author System
 * @version 1.0.0
 */
@Slf4j
@Service
@Transactional
public class QuestionnaireService {

    @Autowired
    private QuestionnaireRepository questionnaireRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AnalysisService analysisService;

    /**
     * 提交问卷
     */
    public QuestionnaireResponse submitQuestionnaire(String userId, QuestionnaireRequest request) {
        try {
            // 创建问卷实体
            Questionnaire questionnaire = new Questionnaire();
            questionnaire.setUserId(userId);
            questionnaire.setType(Questionnaire.Type.valueOf(request.getPredictionType()));

            // 设置基本信息
            questionnaire.setBasicInfo(objectMapper.writeValueAsString(request.getBasicInfo()));

            // 设置性别特定信息
            if ("男".equals(request.getBasicInfo().getGender()) && request.getMaleSpecific() != null) {
                questionnaire.setMaleSpecific(objectMapper.writeValueAsString(request.getMaleSpecific()));
            }
            if ("女".equals(request.getBasicInfo().getGender()) && request.getFemaleSpecific() != null) {
                questionnaire.setFemaleSpecific(objectMapper.writeValueAsString(request.getFemaleSpecific()));
            }

            // 设置其他信息
            if (request.getHypertension() != null) {
                questionnaire.setHypertension(objectMapper.writeValueAsString(request.getHypertension()));
            }
            if (request.getOtherConditions() != null) {
                questionnaire.setOtherConditions(objectMapper.writeValueAsString(request.getOtherConditions()));
            }
            if (request.getLifestyle() != null) {
                questionnaire.setLifestyle(objectMapper.writeValueAsString(request.getLifestyle()));
            }

            // 设置新增字段
            if (request.getDiet() != null) {
                questionnaire.setDiet(objectMapper.writeValueAsString(request.getDiet()));
            }
            if (request.getExercise() != null) {
                questionnaire.setExercise(objectMapper.writeValueAsString(request.getExercise()));
            }
            if (request.getSleep() != null) {
                questionnaire.setSleep(objectMapper.writeValueAsString(request.getSleep()));
            }
            if (request.getOccupation() != null) {
                questionnaire.setOccupation(objectMapper.writeValueAsString(request.getOccupation()));
            }
            if (request.getSmoking() != null) {
                questionnaire.setSmoking(objectMapper.writeValueAsString(request.getSmoking()));
            }
            if (request.getDrinking() != null) {
                questionnaire.setDrinking(objectMapper.writeValueAsString(request.getDrinking()));
            }
            if (request.getStress() != null) {
                questionnaire.setStress(objectMapper.writeValueAsString(request.getStress()));
            }
            if (request.getWeight() != null) {
                questionnaire.setWeight(objectMapper.writeValueAsString(request.getWeight()));
            }

            // 设置实验室检查指标
            if (request.getLabTests() != null) {
                questionnaire.setLabTests(objectMapper.writeValueAsString(request.getLabTests()));
            }

            // 设置冠状动脉病变信息
            if (request.getCoronaryLesion() != null) {
                questionnaire.setCoronaryLesion(objectMapper.writeValueAsString(request.getCoronaryLesion()));
            }

            // 设置目标信息（他人预测时）
            if ("other".equals(request.getPredictionType()) && request.getTargetInfo() != null) {
                questionnaire.setTargetInfo(objectMapper.writeValueAsString(request.getTargetInfo()));
            }

            // 计算风险分数
            int riskScore = calculateRiskScore(request);
            questionnaire.setRiskScore(riskScore);
            questionnaire.setRiskLevel(determineRiskLevel(riskScore));

            // 保存问卷
            try {
                questionnaire = questionnaireRepository.save(questionnaire);
            } catch (org.hibernate.exception.SQLGrammarException e) {
                log.error("保存问卷失败，可能是数据库表不存在: {}", e.getMessage(), e);
                throw new RuntimeException("数据库表 questionnaires 可能不存在，请先执行 database_init.sql 脚本创建数据库表", e);
            } catch (Exception e) {
                log.error("保存问卷失败: {}", e.getMessage(), e);
                throw new RuntimeException("保存问卷失败: " + e.getMessage(), e);
            }

            // 生成并保存风险报告（同步执行，确保报告立即可用）
            try {
                analysisService.generateAndSaveRiskReport(questionnaire);
                log.info("风险报告生成成功，问卷ID: {}", questionnaire.getId());
            } catch (Exception e) {
                log.error("生成风险报告失败，但不影响问卷提交，问卷ID: {}", questionnaire.getId(), e);
                // 不抛出异常，允许问卷提交成功
                // 报告会在下次获取时实时生成
            }

            // 构建响应
            QuestionnaireResponse response = new QuestionnaireResponse();
            response.setQuestionnaireId(questionnaire.getId());
            response.setRiskScore(riskScore);
            response.setRiskLevel(questionnaire.getRiskLevel());
            response.setRecommendations(generateRecommendations(riskScore, request));
            response.setNextAssessmentDate(LocalDate.now().plusMonths(6));

            log.info("问卷提交成功，用户ID: {}, 问卷ID: {}, 风险分数: {}", userId, questionnaire.getId(), riskScore);
            return response;

        } catch (Exception e) {
            log.error("问卷提交失败", e);
            throw new RuntimeException("问卷提交失败: " + e.getMessage());
        }
    }

    /**
     * 计算风险分数
     * 基于表格数据优化：重点关注LDL-C、LDL-C/HDL-C、冠状动脉病变支数、SYNTAX评分等显著差异指标
     * 使用加权评分系统，分数范围：0-100分
     * 评分原则：分数越高，风险越高
     */
    private int calculateRiskScore(QuestionnaireRequest request) {
        double totalScore = 0.0;
        double maxPossibleScore = 0.0;

        // 基础信息评分 (权重: 15%，降低权重因为表格中年龄、性别无显著差异)
        QuestionnaireRequest.BasicInfo basicInfo = request.getBasicInfo();
        if (basicInfo != null) {
            double basicScore = 0.0;
            double basicMaxScore = 0.0;

            // 年龄评分 (最高20分)
            int age = basicInfo.getAge();
            if (age >= 20 && age < 30) {
                basicScore += 5;
            } else if (age >= 30 && age < 40) {
                basicScore += 8;
            } else if (age >= 40 && age < 50) {
                basicScore += 12;
            } else if (age >= 50 && age < 60) {
                basicScore += 16;
            } else if (age >= 60) {
                basicScore += 20;
            }
            basicMaxScore += 20;

            // 性别评分 (最高2分，进一步减低风险占比，表格中P=0.643无显著差异)
            if ("男".equals(basicInfo.getGender())) {
                basicScore += 2;
            }
            basicMaxScore += 2;

            totalScore += basicScore * 0.15;
            maxPossibleScore += basicMaxScore * 0.15;
        }

        // 生活方式评分 (权重: 15%，降低权重)
        QuestionnaireRequest.Lifestyle lifestyle = request.getLifestyle();
        if (lifestyle != null) {
            double lifestyleScore = 0.0;
            double lifestyleMaxScore = 0.0;

            // 吸烟评分 (最高12分)
            if ("每天".equals(lifestyle.getSmoking())) {
                lifestyleScore += 12;
            } else if ("偶尔".equals(lifestyle.getSmoking())) {
                lifestyleScore += 6;
            }
            lifestyleMaxScore += 12;

            // 饮酒评分 (最高8分)
            if (Boolean.TRUE.equals(lifestyle.getHeavyDrinking())) {
                lifestyleScore += 8;
            } else if (Boolean.TRUE.equals(lifestyle.getDrink30days())) {
                lifestyleScore += 4;
            }
            lifestyleMaxScore += 8;

            totalScore += lifestyleScore * 0.15;
            maxPossibleScore += lifestyleMaxScore * 0.15;
        }

        // 新增字段评分 (权重: 20%，降低权重)
        double newFieldsScore = 0.0;
        double newFieldsMaxScore = 0.0;

        // 饮食评分 (最高8分)
        if (request.getDiet() != null) {
            if ("高盐高脂肪".equals(request.getDiet().getType())) {
                newFieldsScore += 8;
            } else if ("低盐低脂肪".equals(request.getDiet().getType())) {
                newFieldsScore += 2;
            } else if ("中等".equals(request.getDiet().getType())) {
                newFieldsScore += 5;
            }
        }
        newFieldsMaxScore += 8;

        // 运动评分 (最高10分)
        if (request.getExercise() != null) {
            if ("不锻炼".equals(request.getExercise().getLevel())) {
                newFieldsScore += 10;
            } else if ("偶尔锻炼".equals(request.getExercise().getLevel())) {
                newFieldsScore += 6;
            } else if ("经常锻炼".equals(request.getExercise().getLevel())) {
                newFieldsScore += 2;
            }
        }
        newFieldsMaxScore += 10;

        // 睡眠评分 (最高6分)
        if (request.getSleep() != null) {
            if ("较差".equals(request.getSleep().getQuality())) {
                newFieldsScore += 6;
            } else if ("一般".equals(request.getSleep().getQuality())) {
                newFieldsScore += 3;
            } else if ("良好".equals(request.getSleep().getQuality())) {
                newFieldsScore += 1;
            }
        }
        newFieldsMaxScore += 6;

        // 职业压力评分 (最高8分)
        if (request.getOccupation() != null) {
            if ("60小时以上".equals(request.getOccupation().getWorkHours())) {
                newFieldsScore += 8;
            } else if ("51-60小时".equals(request.getOccupation().getWorkHours())) {
                newFieldsScore += 6;
            } else if ("41-50小时".equals(request.getOccupation().getWorkHours())) {
                newFieldsScore += 4;
            } else if ("40小时以下".equals(request.getOccupation().getWorkHours())) {
                newFieldsScore += 2;
            }
        }
        newFieldsMaxScore += 8;

        // 压力评分 (最高8分)
        if (request.getStress() != null) {
            double stressScore = 0.0;
            if ("非常大".equals(request.getStress().getWorkStress()) || "很大".equals(request.getStress().getWorkStress())) {
                stressScore += 4;
            } else if ("较大".equals(request.getStress().getWorkStress())) {
                stressScore += 3;
            } else if ("不大".equals(request.getStress().getWorkStress())) {
                stressScore += 1;
            }

            if ("总是".equals(request.getStress().getAnxietyLevel()) || "经常".equals(request.getStress().getAnxietyLevel())) {
                stressScore += 4;
            } else if ("有时".equals(request.getStress().getAnxietyLevel())) {
                stressScore += 2;
            } else if ("从不或偶尔".equals(request.getStress().getAnxietyLevel())) {
                stressScore += 0.5;
            }
            newFieldsScore += stressScore;
        }
        newFieldsMaxScore += 8;

        // 体重评分 (最高5分)
        if (request.getWeight() != null) {
            if ("肥胖".equals(request.getWeight().getStatus())) {
                newFieldsScore += 5;
            } else if ("超重".equals(request.getWeight().getStatus())) {
                newFieldsScore += 3;
            } else if ("偏瘦".equals(request.getWeight().getStatus())) {
                newFieldsScore += 2;
            } else if ("正常".equals(request.getWeight().getStatus())) {
                newFieldsScore += 0.5;
            }
        }
        newFieldsMaxScore += 5;

        totalScore += newFieldsScore * 0.20;
        maxPossibleScore += newFieldsMaxScore * 0.20;

        // 实验室检查指标评分 (权重: 35%，高权重，基于二级问卷标准)
        double labTestsScore = 0.0;
        double labTestsMaxScore = 0.0;
        
        if (request.getLabTests() != null) {
            QuestionnaireRequest.LabTests labTests = request.getLabTests();
            // 使用已定义的 basicInfo 变量
            boolean isMale = basicInfo != null && "男".equals(basicInfo.getGender());
            boolean hasDiabetes = request.getOtherConditions() != null && 
                                  Boolean.TRUE.equals(request.getOtherConditions().getDiabetes());
            boolean hasCoronaryDisease = request.getCoronaryLesion() != null && 
                                        request.getCoronaryLesion().getDiseasedBranches() != null &&
                                        request.getCoronaryLesion().getDiseasedBranches() > 0;
            
            // ========== 血脂相关指标评分 ==========
            
            // 总胆固醇（TC）评分 (最高8分)
            // 基于研究数据：对照组中位数4.41，冠心病组中位数4.53
            // 空值/null时默认为低风险（1分）
            if (labTests.getTotalCholesterol() != null) {
                double tc = labTests.getTotalCholesterol();
                if (hasCoronaryDisease) {
                    // 冠心病患者标准：<4.5mmol/L（更严格）
                    if (tc >= 5.2) {
                        labTestsScore += 8; // 高风险
                    } else if (tc >= 4.5) {
                        labTestsScore += 5; // 中风险
                    } else {
                        labTestsScore += 1; // 正常
                    }
                } else {
                    // 一般人群标准：<4.5mmol/L（低风险），4.5-5.2mmol/L（中风险），≥5.2mmol/L（高风险）
                    if (tc >= 5.2) {
                        labTestsScore += 8; // 高风险（明显高于对照组）
                    } else if (tc >= 4.5) {
                        labTestsScore += 5; // 中风险（接近或达到冠心病组中位数）
                    } else {
                        labTestsScore += 1; // 低风险（接近对照组中位数）
                    }
                }
            } else {
                // 空值/null时默认为低风险
                labTestsScore += 1;
            }
            labTestsMaxScore += 8;
            
            // LDL-C评分 (最高25分，关键指标)
            // 基于研究数据：对照组中位数2.745，冠心病组中位数2.96（P=0.003，显著差异）
            // 空值/null时默认为低风险（一般人群3分，高危人群5分）
            if (labTests.getLdlc() != null) {
                double ldlc = labTests.getLdlc();
                if (hasCoronaryDisease) {
                    // 极高危人群标准：<1.8mmol/L
                    if (ldlc >= 2.6) {
                        labTestsScore += 25; // 极高风险
                    } else if (ldlc >= 1.8) {
                        labTestsScore += 18; // 高风险
                    } else {
                        labTestsScore += 5; // 达标
                    }
                } else if (hasDiabetes || request.getOtherConditions() != null && 
                          Boolean.TRUE.equals(request.getOtherConditions().getHyperlipidemia())) {
                    // 高危人群标准：<2.6mmol/L
                    if (ldlc >= 3.4) {
                        labTestsScore += 25; // 高风险
                    } else if (ldlc >= 2.6) {
                        labTestsScore += 18; // 中高风险
                    } else {
                        labTestsScore += 5; // 达标
                    }
                } else {
                    // 一般人群标准：根据研究数据，<2.8mmol/L（低风险），2.8-3.4mmol/L（中风险），≥3.4mmol/L（高风险）
                    if (ldlc >= 3.4) {
                        labTestsScore += 25; // 高风险（明显高于对照组，接近临床高值）
                    } else if (ldlc >= 2.8) {
                        labTestsScore += 18; // 中高风险（接近或达到冠心病组中位数）
                    } else if (ldlc >= 2.6) {
                        labTestsScore += 12; // 中等风险
                    } else {
                        labTestsScore += 3; // 低风险（接近对照组中位数）
                    }
                }
            } else {
                // 空值/null时默认为低风险
                if (hasCoronaryDisease || hasDiabetes || (request.getOtherConditions() != null && 
                    Boolean.TRUE.equals(request.getOtherConditions().getHyperlipidemia()))) {
                    labTestsScore += 5; // 高危人群的低风险分数
                } else {
                    labTestsScore += 3; // 一般人群的低风险分数
                }
            }
            labTestsMaxScore += 25;
            
            // HDL-C评分 (最高8分，过低增加风险)
            // 基于研究数据：对照组中位数1.14，冠心病组中位数1.0（P<0.001，极显著差异）
            // 临床正常值：男性≥1.0mmol/L，女性≥1.3mmol/L
            // 空值/null时默认为低风险（0分，不增加风险）
            if (labTests.getHdlc() != null) {
                double hdlc = labTests.getHdlc();
                // 根据研究数据：≥1.15mmol/L（低风险），1.0-1.15mmol/L（中风险），<1.0mmol/L（高风险）
                // 对于女性，如果低于临床正常值1.3，即使≥1.15也需考虑风险
                if (hdlc < 1.0) {
                    labTestsScore += 8; // 高风险（接近或低于冠心病组中位数）
                } else if (hdlc < 1.15) {
                    labTestsScore += 5; // 中风险（介于两组中位数之间）
                } else if (!isMale && hdlc < 1.3) {
                    // 女性低于临床正常值，但高于研究数据中位数
                    labTestsScore += 3; // 低中风险
                } else {
                    labTestsScore += 0; // 低风险（接近或高于对照组中位数），不增加风险
                }
            } else {
                // 空值/null时默认为低风险（不增加风险）
                labTestsScore += 0;
            }
            labTestsMaxScore += 8;
            
            // LDL-C/HDL-C比值评分 (最高15分，关键指标)
            // 基于研究数据：对照组中位数约2.41，冠心病组中位数约2.96
            // 空值/null时默认为低风险（4分）
            Double ldlcHdlcRatio = labTests.getLdlcHdlcRatio();
            if (ldlcHdlcRatio == null && labTests.getLdlc() != null && labTests.getHdlc() != null && labTests.getHdlc() > 0) {
                // 自动计算比值
                ldlcHdlcRatio = labTests.getLdlc() / labTests.getHdlc();
            }
            if (ldlcHdlcRatio != null) {
                if (ldlcHdlcRatio >= 3.0) {
                    labTestsScore += 15; // 高风险（明显高于对照组）
                } else if (ldlcHdlcRatio >= 2.5) {
                    labTestsScore += 12; // 中高风险（接近冠心病组水平）
                } else {
                    labTestsScore += 4; // 低风险（接近对照组水平）
                }
            } else {
                // 空值/null时默认为低风险
                labTestsScore += 4;
            }
            labTestsMaxScore += 15;
            
            // 甘油三酯（TG）评分 (最高6分)
            // 基于研究数据：对照组中位数1.245，冠心病组中位数1.41
            // 空值/null时默认为低风险（0.5分）
            if (labTests.getTriglycerides() != null) {
                double tg = labTests.getTriglycerides();
                // 根据研究数据：<1.3mmol/L（低风险），1.3-1.7mmol/L（中风险），≥1.7mmol/L（高风险）
                if (tg >= 1.7) {
                    labTestsScore += 6; // 高风险（明显高于对照组）
                } else if (tg >= 1.3) {
                    labTestsScore += 4; // 中风险（接近或达到冠心病组中位数）
                } else {
                    labTestsScore += 0.5; // 低风险（接近对照组中位数）
                }
            } else {
                // 空值/null时默认为低风险
                labTestsScore += 0.5;
            }
            labTestsMaxScore += 6;
            
            // 载脂蛋白A1（ApoA1）评分 (最高6分)
            // 基于研究数据：对照组中位数1.23，冠心病组中位数1.17（P<0.001，极显著差异）
            // 空值/null时默认为低风险（0.5分）
            if (labTests.getApoa1() != null) {
                double apoa1 = labTests.getApoa1();
                // 根据研究数据和临床标准：≥1.25g/L（低风险），1.15-1.25g/L（中风险），<1.15g/L（高风险）
                if (apoa1 > 1.6) {
                    labTestsScore += 0; // 理想值
                } else if (apoa1 >= 1.0) {
                    if (apoa1 >= 1.25) {
                        labTestsScore += 0.5; // 低风险（接近或高于对照组中位数）
                    } else if (apoa1 >= 1.15) {
                        labTestsScore += 4; // 中风险（介于两组中位数之间）
                    } else {
                        labTestsScore += 6; // 高风险（接近或低于冠心病组中位数）
                    }
                } else if (apoa1 >= 0.9) {
                    labTestsScore += 4; // 中风险
                } else {
                    labTestsScore += 6; // 高风险
                }
            } else {
                // 空值/null时默认为低风险
                labTestsScore += 0.5;
            }
            labTestsMaxScore += 6;
            
            // 载脂蛋白B（ApoB）评分 (最高8分，关键指标)
            // 基于研究数据：对照组中位数0.86，冠心病组中位数0.95（P<0.001，极显著差异）
            // 空值/null时默认为低风险（1分）
            if (labTests.getApob() != null) {
                double apob = labTests.getApob();
                // 根据研究数据和临床标准：<0.90g/L（低风险），0.90-1.0g/L（中风险），≥1.0g/L（高风险）
                if (apob >= 1.0) {
                    labTestsScore += 8; // 高风险（明显高于对照组）
                } else if (apob >= 0.90) {
                    labTestsScore += 5; // 中风险（接近或达到冠心病组中位数）
                } else {
                    labTestsScore += 1; // 低风险（接近对照组中位数）
                }
            } else {
                // 空值/null时默认为低风险
                labTestsScore += 1;
            }
            labTestsMaxScore += 8;
            
            // 载脂蛋白A1/B比值评分 (最高15分，关键指标)
            // 基于研究数据：对照组中位数1.481，冠心病组中位数1.22（P<0.001，极显著差异）
            // 空值/null时默认为低风险（0分）
            Double apoa1ApobRatio = labTests.getApoa1ApobRatio();
            if (apoa1ApobRatio == null && labTests.getApoa1() != null && labTests.getApob() != null && labTests.getApob() > 0) {
                // 自动计算比值
                apoa1ApobRatio = labTests.getApoa1() / labTests.getApob();
            }
            if (apoa1ApobRatio != null) {
                if (apoa1ApobRatio >= 1.50) {
                    labTestsScore += 0; // 低风险（接近或高于对照组中位数）
                } else if (apoa1ApobRatio >= 1.30) {
                    labTestsScore += 8; // 中风险（介于两组中位数之间）
                } else {
                    labTestsScore += 15; // 高风险（接近或低于冠心病组中位数）
                }
            } else {
                // 空值/null时默认为低风险
                labTestsScore += 0;
            }
            labTestsMaxScore += 15;
            
            // 脂蛋白(a)（Lp(a)）评分 (最高8分)
            // 空值/null时默认为低风险（0.5分）
            if (labTests.getLpa() != null) {
                double lpa = labTests.getLpa();
                // 正常范围：<30mg/dL
                if (lpa >= 50) {
                    labTestsScore += 8; // 高风险
                } else if (lpa >= 30) {
                    labTestsScore += 5; // 中风险
                } else {
                    labTestsScore += 0.5; // 正常
                }
            } else {
                // 空值/null时默认为低风险
                labTestsScore += 0.5;
            }
            labTestsMaxScore += 8;
            
            // ========== 血压与血糖评分 ==========
            
            // 血压评分 (最高12分)
            // 空值/null时默认为低风险（收缩压和舒张压各0.5分，共1分）
            if (labTests.getSystolicBloodPressure() != null || labTests.getDiastolicBloodPressure() != null) {
                int sbp = labTests.getSystolicBloodPressure() != null ? labTests.getSystolicBloodPressure() : 0;
                int dbp = labTests.getDiastolicBloodPressure() != null ? labTests.getDiastolicBloodPressure() : 0;
                
                // 合并糖尿病或肾病标准：<130/80mmHg
                int sbpThreshold = hasDiabetes ? 130 : 140;
                int dbpThreshold = hasDiabetes ? 80 : 90;
                
                double bpScore = 0.0;
                if (sbp > 0) {
                    if (sbp >= sbpThreshold + 20) {
                        bpScore += 6; // 高风险
                    } else if (sbp >= sbpThreshold) {
                        bpScore += 4; // 中风险
                    } else {
                        bpScore += 0.5; // 正常
                    }
                } else {
                    // 收缩压为空，默认为低风险
                    bpScore += 0.5;
                }
                if (dbp > 0) {
                    if (dbp >= dbpThreshold + 10) {
                        bpScore += 6; // 高风险
                    } else if (dbp >= dbpThreshold) {
                        bpScore += 4; // 中风险
                    } else {
                        bpScore += 0.5; // 正常
                    }
                } else {
                    // 舒张压为空，默认为低风险
                    bpScore += 0.5;
                }
                labTestsScore += bpScore;
            } else {
                // 血压全部为空，默认为低风险
                labTestsScore += 1.0; // 收缩压和舒张压各0.5分
            }
            labTestsMaxScore += 12;
            
            // 空腹血糖评分 (最高8分)
            // 基于研究数据：对照组中位数4.63，冠心病组中位数4.94（P=0.001，显著差异）
            // 空值/null时默认为低风险（0.5分）
            if (labTests.getFastingGlucose() != null) {
                double fbg = labTests.getFastingGlucose();
                // 根据研究数据和临床标准：<5.0mmol/L（低风险），5.0-5.5mmol/L（中风险），≥5.5mmol/L（高风险）
                if (fbg >= 7.0) {
                    labTestsScore += 8; // 高风险（糖尿病）
                } else if (fbg >= 6.1) {
                    labTestsScore += 5; // 中高风险（糖尿病前期）
                } else if (fbg >= 5.5) {
                    labTestsScore += 3; // 中风险（接近或超过冠心病组中位数）
                } else if (fbg >= 5.0) {
                    labTestsScore += 2; // 低中风险（介于两组中位数之间）
                } else {
                    labTestsScore += 0.5; // 低风险（接近对照组中位数）
                }
            } else {
                // 空值/null时默认为低风险
                labTestsScore += 0.5;
            }
            labTestsMaxScore += 8;
            
            // 餐后2小时血糖评分 (最高6分)
            // 空值/null时默认为低风险（0.5分）
            if (labTests.getPostprandialGlucose() != null) {
                double ppg = labTests.getPostprandialGlucose();
                // 正常范围：<7.8mmol/L
                if (ppg >= 11.1) {
                    labTestsScore += 6; // 高风险（糖尿病）
                } else if (ppg >= 7.8) {
                    labTestsScore += 4; // 中风险（糖尿病前期）
                } else {
                    labTestsScore += 0.5; // 正常
                }
            } else {
                // 空值/null时默认为低风险
                labTestsScore += 0.5;
            }
            labTestsMaxScore += 6;
            
            // 糖化血红蛋白评分 (最高6分)
            // 基于研究数据：对照组中位数5.9，冠心病组中位数6.0（P=0.002，显著差异）
            // 空值/null时默认为低风险（0.5分）
            if (labTests.getHba1c() != null) {
                double hba1c = labTests.getHba1c();
                // 根据研究数据和临床标准：<6.0%（低风险），6.0-6.5%（中风险），≥6.5%（高风险）
                if (hba1c >= 7.0) {
                    labTestsScore += 6; // 高风险（糖尿病控制不佳）
                } else if (hba1c >= 6.5) {
                    labTestsScore += 4; // 中高风险（糖尿病）
                } else if (hba1c >= 6.0) {
                    labTestsScore += 2; // 中风险（接近或达到冠心病组中位数）
                } else {
                    labTestsScore += 0.5; // 低风险（对照组中位数水平）
                }
            } else {
                // 空值/null时默认为低风险
                labTestsScore += 0.5;
            }
            labTestsMaxScore += 6;
            
            // 随机血糖评分 (最高8分)
            // 基于研究数据：对照组中位数5.84，冠心病组中位数6.4（P=0.023，显著差异）
            // 空值/null时默认为低风险（0.5分）
            if (labTests.getRandomGlucose() != null) {
                double randomGlucose = labTests.getRandomGlucose();
                // 根据研究数据和临床标准：<6.0mmol/L（低风险），6.0-6.5mmol/L（中风险），≥6.5mmol/L（高风险）
                if (randomGlucose >= 11.1) {
                    labTestsScore += 8; // 高风险（可能糖尿病）
                } else if (randomGlucose >= 7.8) {
                    labTestsScore += 4; // 中风险（血糖异常）
                } else if (randomGlucose >= 6.5) {
                    labTestsScore += 3; // 中风险（接近或超过冠心病组中位数）
                } else if (randomGlucose >= 6.0) {
                    labTestsScore += 2; // 低中风险（介于两组中位数之间）
                } else {
                    labTestsScore += 0.5; // 低风险（接近对照组中位数）
                }
            } else {
                // 空值/null时默认为低风险
                labTestsScore += 0.5;
            }
            labTestsMaxScore += 8;
            
            // ========== 心肌损伤标志物评分 ==========
            
            // 肌钙蛋白评分 (最高15分，关键指标)
            // 空值/null时默认为低风险（0分，正常）
            if (labTests.getTroponinT() != null || labTests.getTroponinI() != null) {
                double troponin = labTests.getTroponinT() != null ? labTests.getTroponinT() : 
                                 (labTests.getTroponinI() != null ? labTests.getTroponinI() : 0);
                // 正常值：<0.1ng/mL
                if (troponin >= 0.5) {
                    labTestsScore += 15; // 极高风险（可能急性心梗）
                } else if (troponin >= 0.1) {
                    labTestsScore += 10; // 高风险（心肌损伤）
                } else {
                    labTestsScore += 0; // 正常
                }
            } else {
                // 空值/null时默认为低风险（正常）
                labTestsScore += 0;
            }
            labTestsMaxScore += 15;
            
            // CK-MB评分 (最高8分)
            // 空值/null时默认为低风险（0分，正常）
            if (labTests.getCkMb() != null || labTests.getCkMbPercentage() != null) {
                double ckMb = labTests.getCkMb() != null ? labTests.getCkMb() : 0;
                double ckMbPercent = labTests.getCkMbPercentage() != null ? labTests.getCkMbPercentage() : 0;
                // 正常范围：<5U/L或<5%
                if (ckMb >= 10 || ckMbPercent >= 10) {
                    labTestsScore += 8; // 高风险
                } else if (ckMb >= 5 || ckMbPercent >= 5) {
                    labTestsScore += 5; // 中风险
                } else {
                    labTestsScore += 0; // 正常
                }
            } else {
                // 空值/null时默认为低风险（正常）
                labTestsScore += 0;
            }
            labTestsMaxScore += 8;
            
            // ========== 其他相关指标评分 ==========
            
            // 超敏C反应蛋白（hs-CRP）评分 (最高6分)
            // 空值/null时默认为低风险（0分，理想值）
            if (labTests.getHsCrp() != null) {
                double hsCrp = labTests.getHsCrp();
                // 正常范围：<3mg/L；理想值<1mg/L
                if (hsCrp >= 10) {
                    labTestsScore += 6; // 高风险（严重炎症）
                } else if (hsCrp >= 3) {
                    labTestsScore += 4; // 中风险
                } else if (hsCrp >= 1) {
                    labTestsScore += 2; // 低风险
                } else {
                    labTestsScore += 0; // 理想值
                }
            } else {
                // 空值/null时默认为低风险（理想值）
                labTestsScore += 0;
            }
            labTestsMaxScore += 6;
            
            // 天冬氨酸氨基转移酶（AST）评分 (最高5分)
            // 空值/null时默认为低风险（0分，正常）
            if (labTests.getAst() != null) {
                double ast = labTests.getAst();
                double astThreshold = isMale ? 40 : 34;
                if (ast >= 80) {
                    labTestsScore += 5; // 高风险（需排除心肌损伤）
                } else if (ast >= astThreshold) {
                    labTestsScore += 3; // 中风险（需进一步检查）
                } else {
                    labTestsScore += 0; // 正常
                }
            } else {
                // 空值/null时默认为低风险（正常）
                labTestsScore += 0;
            }
            labTestsMaxScore += 5;
            
            // 尿酸（Uric Acid）评分 (最高6分)
            // 基于研究数据：对照组中位数357.0，冠心病组中位数384.0（P=0.037，显著差异）
            // 空值/null时默认为低风险（0.5分）
            if (labTests.getUricAcid() != null) {
                double uricAcid = labTests.getUricAcid();
                double highRiskThreshold = isMale ? 540 : 480;
                double normalThreshold = isMale ? 420 : 360;
                // 根据研究数据和临床标准：<365µmol/L（低风险），365-420µmol/L（中风险），≥420µmol/L（高风险）
                if (uricAcid >= highRiskThreshold) {
                    labTestsScore += 6; // 高风险
                } else if (uricAcid >= normalThreshold) {
                    labTestsScore += 4; // 中风险（接近或达到冠心病组中位数）
                } else if (uricAcid >= 365) {
                    labTestsScore += 2; // 低中风险（介于两组中位数之间）
                } else {
                    labTestsScore += 0.5; // 低风险（接近对照组中位数）
                }
            } else {
                // 空值/null时默认为低风险
                labTestsScore += 0.5;
            }
            labTestsMaxScore += 6;
            
            // 同型半胱氨酸（Homocysteine）评分 (最高8分)
            // 空值/null时默认为低风险（0分，理想值）
            if (labTests.getHomocysteine() != null) {
                double hcy = labTests.getHomocysteine();
                // 正常范围：<15µmol/L（理想值<10µmol/L）
                if (hcy >= 30) {
                    labTestsScore += 8; // 高风险
                } else if (hcy >= 15) {
                    labTestsScore += 5; // 中风险
                } else if (hcy >= 10) {
                    labTestsScore += 2; // 轻度升高
                } else {
                    labTestsScore += 0; // 理想值
                }
            } else {
                // 空值/null时默认为低风险（理想值）
                labTestsScore += 0;
            }
            labTestsMaxScore += 8;
            
            // 左心室射血分数（LVEF）评分 (最高10分)
            // 空值/null时默认为低风险（0分，正常）
            if (labTests.getLvef() != null) {
                double lvef = labTests.getLvef();
                // 正常范围：≥55%
                if (lvef < 40) {
                    labTestsScore += 10; // 高风险（严重心功能不全）
                } else if (lvef < 50) {
                    labTestsScore += 6; // 中高风险（心功能不全）
                } else if (lvef < 55) {
                    labTestsScore += 3; // 中风险（轻度降低）
                } else {
                    labTestsScore += 0; // 正常
                }
            } else {
                // 空值/null时默认为低风险（正常）
                labTestsScore += 0;
            }
            labTestsMaxScore += 10;
            
            // 体重指数（BMI）评分 (最高6分)
            // 空值/null时默认为低风险（0分，正常）
            if (labTests.getBmi() != null) {
                double bmi = labTests.getBmi();
                // 正常范围：18.5-23.9 kg/m²（中国标准）
                if (bmi >= 28) {
                    labTestsScore += 6; // 高风险（肥胖）
                } else if (bmi >= 24) {
                    labTestsScore += 3; // 中风险（超重）
                } else if (bmi >= 18.5) {
                    labTestsScore += 0; // 正常
                } else {
                    labTestsScore += 2; // 中风险（偏瘦也可能增加风险）
                }
            } else {
                // 空值/null时默认为低风险（正常）
                labTestsScore += 0;
            }
            labTestsMaxScore += 6;
            
            // 红细胞计数（RBC）评分 (最高4分)
            // 空值/null时默认为低风险（0分，正常）
            if (labTests.getRbc() != null) {
                double rbc = labTests.getRbc();
                double rbcHigh = isMale ? 5.5 : 5.0;
                double rbcLow = isMale ? 4.0 : 3.5;
                double rbcVeryLow = isMale ? 3.5 : 3.0;
                if (rbc > rbcHigh) {
                    labTestsScore += 4; // 中风险（需排除真性红细胞增多症）
                } else if (rbc < rbcVeryLow) {
                    labTestsScore += 4; // 中风险（贫血）
                } else if (rbc < rbcLow) {
                    labTestsScore += 2; // 轻度降低
                } else {
                    labTestsScore += 0; // 正常
                }
            } else {
                // 空值/null时默认为低风险（正常）
                labTestsScore += 0;
            }
            labTestsMaxScore += 4;
            
            // 白细胞计数（WBC）评分 (最高3分)
            // 基于研究数据：对照组中位数6.8，冠心病组中位数7.03（P=0.029，显著差异）
            // 空值/null时默认为低风险（0分）
            if (labTests.getWbc() != null) {
                double wbc = labTests.getWbc();
                // 根据研究数据：<7.0×10⁹/L（低风险），7.0-8.5×10⁹/L（中风险），≥8.5×10⁹/L（高风险）
                if (wbc >= 12) {
                    labTestsScore += 3; // 中风险（需排除感染）
                } else if (wbc >= 8.5) {
                    labTestsScore += 2; // 中风险（明显高于对照组）
                } else if (wbc >= 7.0) {
                    labTestsScore += 1; // 低中风险（接近或达到冠心病组中位数）
                } else if (wbc >= 3.5) {
                    labTestsScore += 0; // 低风险（接近对照组中位数）
                } else {
                    labTestsScore += 2; // 中风险（需排除免疫抑制）
                }
            } else {
                // 空值/null时默认为低风险
                labTestsScore += 0;
            }
            labTestsMaxScore += 3;
            
            // 肌酐（Creatinine）评分 (最高8分)
            // 基于研究数据：对照组中位数77.0，冠心病组中位数80.0（P=0.024，显著差异）
            // 空值/null时默认为低风险（0分）
            if (labTests.getCreatinine() != null) {
                double creatinine = labTests.getCreatinine();
                double highRiskThreshold = isMale ? 177 : 159;
                double midRiskThreshold = isMale ? 133 : 124;
                // 根据研究数据和临床标准：<78µmol/L（低风险），78-90µmol/L（中风险），≥90µmol/L（高风险）
                if (creatinine >= highRiskThreshold) {
                    labTestsScore += 8; // 高风险（肾功能不全）
                } else if (creatinine >= midRiskThreshold) {
                    labTestsScore += 5; // 中风险（肾功能轻度受损）
                } else if (creatinine >= 90) {
                    labTestsScore += 3; // 中风险（明显高于对照组）
                } else if (creatinine >= 78) {
                    labTestsScore += 2; // 低中风险（接近或达到冠心病组中位数）
                } else {
                    labTestsScore += 0; // 低风险（接近对照组中位数）
                }
            } else {
                // 空值/null时默认为低风险
                labTestsScore += 0;
            }
            labTestsMaxScore += 8;
            
            // 肾小球滤过率（eGFR）评分 (最高10分)
            // 空值/null时默认为低风险（0分，正常）
            if (labTests.getEgfr() != null) {
                double egfr = labTests.getEgfr();
                // 正常范围：≥90 ml/min/1.73m²
                if (egfr < 30) {
                    labTestsScore += 10; // 高风险（中重度肾功能不全）
                } else if (egfr < 60) {
                    labTestsScore += 6; // 中高风险（中度肾功能不全）
                } else if (egfr < 90) {
                    labTestsScore += 2; // 中风险（轻度降低）
                } else {
                    labTestsScore += 0; // 正常
                }
            } else {
                // 空值/null时默认为低风险（正常）
                labTestsScore += 0;
            }
            labTestsMaxScore += 10;
            
            // 纤维蛋白原（Fibrinogen）评分 (最高8分)
            // 基于研究数据：对照组中位数2.855，冠心病组中位数3.09（P=0.002，显著差异）
            // 空值/null时默认为低风险（1分）
            if (labTests.getFibrinogen() != null) {
                double fibrinogen = labTests.getFibrinogen();
                // 根据研究数据：<3.0g/L（低风险），3.0-3.5g/L（中风险），≥3.5g/L（高风险）
                if (fibrinogen >= 3.5) {
                    labTestsScore += 8; // 高风险（明显高于对照组）
                } else if (fibrinogen >= 3.0) {
                    labTestsScore += 5; // 中风险（接近或达到冠心病组中位数）
                } else {
                    labTestsScore += 1; // 低风险（接近对照组中位数）
                }
            } else {
                // 空值/null时默认为低风险
                labTestsScore += 1;
            }
            labTestsMaxScore += 8;
            
            // 冠脉影像学评分 (最高10分)
            // 空值/null时默认为低风险（0.5分，正常）
            if (labTests.getStenosisPercentage() != null) {
                int stenosis = labTests.getStenosisPercentage();
                // 血管狭窄<50%为轻度，≥50%需结合症状诊断冠心病
                if (stenosis >= 70) {
                    labTestsScore += 10; // 高风险（严重狭窄）
                } else if (stenosis >= 50) {
                    labTestsScore += 7; // 中高风险（中度狭窄）
                } else if (stenosis >= 30) {
                    labTestsScore += 4; // 中等风险（轻度狭窄）
                } else {
                    labTestsScore += 0.5; // 正常
                }
            } else if (labTests.getCoronaryImagingResult() != null) {
                String result = labTests.getCoronaryImagingResult().toLowerCase();
                if (result.contains("严重") || result.contains("重度") || result.contains("70%") || result.contains(">70")) {
                    labTestsScore += 10;
                } else if (result.contains("中度") || result.contains("50%") || result.contains(">50")) {
                    labTestsScore += 7;
                } else if (result.contains("轻度") || result.contains("30%")) {
                    labTestsScore += 4;
                } else {
                    labTestsScore += 0.5;
                }
            } else {
                // 空值/null时默认为低风险（正常）
                labTestsScore += 0.5;
            }
            labTestsMaxScore += 10;
        }
        
        totalScore += labTestsScore * 0.35;
        maxPossibleScore += labTestsMaxScore * 0.35;

        // 冠状动脉病变信息评分 (权重: 20%，高权重，基于表格数据：病变支数和SYNTAX评分是显著预测因子)
        // 非MACCE组: 病变支数 1.43 ± 0.62, SYNTAX 11.09 ± 1.97
        // MACCE组: 病变支数 2.15 ± 0.80, SYNTAX 13.85 ± 2.39 (P<0.001)
        double coronaryScore = 0.0;
        double coronaryMaxScore = 0.0;
        
        if (request.getCoronaryLesion() != null) {
            QuestionnaireRequest.CoronaryLesion lesion = request.getCoronaryLesion();
            
            // 冠状动脉病变支数评分 (最高15分，关键指标)
            if (lesion.getDiseasedBranches() != null) {
                int branches = lesion.getDiseasedBranches();
                // 参考值：非MACCE组均值1.43，MACCE组均值2.15
                if (branches >= 3) {
                    coronaryScore += 15; // 高风险（三支病变）
                } else if (branches == 2) {
                    coronaryScore += 10; // 中高风险
                } else if (branches == 1) {
                    coronaryScore += 5; // 中等风险
                } else {
                    coronaryScore += 1; // 低风险
                }
            }
            coronaryMaxScore += 15;
            
            // SYNTAX评分 (最高20分，关键指标)
            if (lesion.getSyntaxScore() != null) {
                double syntax = lesion.getSyntaxScore();
                // 参考值：非MACCE组均值11.09，MACCE组均值13.85
                if (syntax >= 15.0) {
                    coronaryScore += 20; // 高风险
                } else if (syntax >= 13.0) {
                    coronaryScore += 15; // 中高风险
                } else if (syntax >= 11.0) {
                    coronaryScore += 10; // 中等风险
                } else if (syntax >= 9.0) {
                    coronaryScore += 5; // 低风险
                } else {
                    coronaryScore += 2; // 极低风险
                }
            }
            coronaryMaxScore += 20;
            
            // 三支病变额外评分 (最高5分)
            if (Boolean.TRUE.equals(lesion.getThreeVesselDisease())) {
                coronaryScore += 5;
            }
            coronaryMaxScore += 5;
        }
        
        totalScore += coronaryScore * 0.20;
        maxPossibleScore += coronaryMaxScore * 0.20;

        // 计算最终分数 (0-100分，分数越高风险越高)
        int finalScore;
        if (maxPossibleScore > 0) {
            // 使用比例计算，映射到0-100分范围
            // 确保分数越高，风险越高
            double ratio = totalScore / maxPossibleScore;
            // 直接映射到0-100分范围
            finalScore = (int) Math.round(ratio * 100);
        } else {
            finalScore = 0; // 最低分数（无风险）
        }

        // 确保分数在合理范围内 (0-100)
        finalScore = Math.max(0, Math.min(100, finalScore));
        
        log.debug("风险评分计算完成: 原始得分={}/{}, 比例={}, 最终分数={}", 
                totalScore, maxPossibleScore, 
                maxPossibleScore > 0 ? totalScore / maxPossibleScore : 0, 
                finalScore);
        
        return finalScore;
    }

    /**
     * 确定风险等级
     * 基于分数范围：0-100分，分数越高风险越高
     * - 0-29分：低风险
     * - 30-59分：中等风险
     * - 60-100分：高风险
     */
    private String determineRiskLevel(int score) {
        if (score < 30) {
            return "低风险";
        } else if (score < 60) {
            return "中风险";
        } else {
            return "高风险";
        }
    }

    /**
     * 生成建议
     * 基于表格数据的关键指标生成针对性建议
     */
    private List<QuestionnaireResponse.Recommendation> generateRecommendations(int score, QuestionnaireRequest request) {
        List<QuestionnaireResponse.Recommendation> recommendations = new ArrayList<>();

        // 基于风险分数生成通用建议
        if (score >= 60) {
            QuestionnaireResponse.Recommendation rec = new QuestionnaireResponse.Recommendation();
            rec.setCategory("综合评估");
            rec.setTitle("建议立即就医评估");
            rec.setDescription("您的心血管疾病风险较高，建议立即就医进行专业评估和干预");
            rec.setPriority("高");
            recommendations.add(rec);
        }

        // 基于实验室检查指标生成建议（关键指标）
        if (request.getLabTests() != null) {
            QuestionnaireRequest.LabTests labTests = request.getLabTests();
            
            // LDL-C建议
            if (labTests.getLdlc() != null && labTests.getLdlc() >= 3.0) {
                QuestionnaireResponse.Recommendation rec = new QuestionnaireResponse.Recommendation();
                rec.setCategory("血脂管理");
                rec.setTitle("LDL-C水平偏高，建议降脂治疗");
                rec.setDescription(String.format("您的LDL-C为%.2f mmol/L，显著高于正常范围（非MACCE组均值1.93）。建议咨询医生，考虑他汀类药物治疗，目标值<2.6 mmol/L", labTests.getLdlc()));
                rec.setPriority("高");
                recommendations.add(rec);
            } else if (labTests.getLdlc() != null && labTests.getLdlc() >= 2.5) {
                QuestionnaireResponse.Recommendation rec = new QuestionnaireResponse.Recommendation();
                rec.setCategory("血脂管理");
                rec.setTitle("LDL-C水平偏高，建议改善生活方式");
                rec.setDescription(String.format("您的LDL-C为%.2f mmol/L，建议通过饮食控制和运动降低LDL-C水平", labTests.getLdlc()));
                rec.setPriority("中");
                recommendations.add(rec);
            }
            
            // LDL-C/HDL-C比值建议
            Double ldlcHdlcRatio = labTests.getLdlcHdlcRatio();
            if (ldlcHdlcRatio == null && labTests.getLdlc() != null && labTests.getHdlc() != null && labTests.getHdlc() > 0) {
                ldlcHdlcRatio = labTests.getLdlc() / labTests.getHdlc();
            }
            
            if (ldlcHdlcRatio != null && ldlcHdlcRatio >= 3.0) {
                QuestionnaireResponse.Recommendation rec = new QuestionnaireResponse.Recommendation();
                rec.setCategory("血脂管理");
                rec.setTitle("LDL-C/HDL-C比值异常，风险显著增加");
                rec.setDescription(String.format("您的LDL-C/HDL-C比值为%.2f，显著高于正常范围（非MACCE组均值1.82）。这是MACCE的强预测因子，建议立即就医评估", ldlcHdlcRatio));
                rec.setPriority("高");
                recommendations.add(rec);
            }
        }

        // 基于冠状动脉病变信息生成建议（关键指标）
        if (request.getCoronaryLesion() != null) {
            QuestionnaireRequest.CoronaryLesion lesion = request.getCoronaryLesion();
            
            // 病变支数建议
            if (lesion.getDiseasedBranches() != null && lesion.getDiseasedBranches() >= 3) {
                QuestionnaireResponse.Recommendation rec = new QuestionnaireResponse.Recommendation();
                rec.setCategory("冠状动脉病变");
                rec.setTitle("三支病变，建议积极治疗");
                rec.setDescription("您存在三支冠状动脉病变，这是MACCE的显著危险因素，建议立即就医进行血运重建评估");
                rec.setPriority("高");
                recommendations.add(rec);
            } else if (lesion.getDiseasedBranches() != null && lesion.getDiseasedBranches() == 2) {
                QuestionnaireResponse.Recommendation rec = new QuestionnaireResponse.Recommendation();
                rec.setCategory("冠状动脉病变");
                rec.setTitle("双支病变，建议定期监测");
                rec.setDescription("您存在双支冠状动脉病变，建议定期复查并积极控制危险因素");
                rec.setPriority("中");
                recommendations.add(rec);
            }
            
            // SYNTAX评分建议
            if (lesion.getSyntaxScore() != null && lesion.getSyntaxScore() >= 15.0) {
                QuestionnaireResponse.Recommendation rec = new QuestionnaireResponse.Recommendation();
                rec.setCategory("冠状动脉病变");
                rec.setTitle("SYNTAX评分高，建议CABG评估");
                rec.setDescription(String.format("您的SYNTAX评分为%.2f，显著高于正常范围（非MACCE组均值11.09），建议考虑冠状动脉旁路移植术（CABG）", lesion.getSyntaxScore()));
                rec.setPriority("高");
                recommendations.add(rec);
            } else if (lesion.getSyntaxScore() != null && lesion.getSyntaxScore() >= 13.0) {
                QuestionnaireResponse.Recommendation rec = new QuestionnaireResponse.Recommendation();
                rec.setCategory("冠状动脉病变");
                rec.setTitle("SYNTAX评分偏高，建议密切监测");
                rec.setDescription(String.format("您的SYNTAX评分为%.2f，建议定期复查并评估是否需要血运重建", lesion.getSyntaxScore()));
                rec.setPriority("中");
                recommendations.add(rec);
            }
        }

        // 基于生活方式因素生成建议
        if (request.getLifestyle() != null && "每天".equals(request.getLifestyle().getSmoking())) {
            QuestionnaireResponse.Recommendation rec = new QuestionnaireResponse.Recommendation();
            rec.setCategory("生活方式");
            rec.setTitle("建议戒烟");
            rec.setDescription("吸烟是心血管疾病的重要危险因素，建议制定戒烟计划，可寻求专业帮助");
            rec.setPriority("高");
            recommendations.add(rec);
        }

        if (request.getExercise() != null && "不锻炼".equals(request.getExercise().getLevel())) {
            QuestionnaireResponse.Recommendation rec = new QuestionnaireResponse.Recommendation();
            rec.setCategory("运动");
            rec.setTitle("建议增加运动");
            rec.setDescription("缺乏运动会增加心血管疾病风险，建议每周至少进行150分钟中等强度运动");
            rec.setPriority("中");
            recommendations.add(rec);
        }

        if (request.getDiet() != null && "高盐高脂肪".equals(request.getDiet().getType())) {
            QuestionnaireResponse.Recommendation rec = new QuestionnaireResponse.Recommendation();
            rec.setCategory("饮食");
            rec.setTitle("建议改善饮食");
            rec.setDescription("高盐高脂肪饮食不利于心血管健康，建议采用低盐低脂饮食，有助于降低LDL-C水平");
            rec.setPriority("中");
            recommendations.add(rec);
        }

        return recommendations;
    }
}
