package com.coronary.heartdisease.service;

import com.coronary.heartdisease.entity.Questionnaire;
import com.coronary.heartdisease.entity.RiskReport;
import com.coronary.heartdisease.repository.QuestionnaireRepository;
import com.coronary.heartdisease.repository.RiskReportRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 风险评估分析服务
 *
 * @author System
 * @version 1.0.0
 */
@Slf4j
@Service
public class AnalysisService {

    @Autowired
    private QuestionnaireRepository questionnaireRepository;

    @Autowired
    private RiskReportRepository riskReportRepository;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 获取风险分析报告
     * 优先从数据库读取，如果不存在则实时计算并保存
     *
     * @param questionnaireId 问卷ID
     * @param userId 用户ID（用于权限验证）
     * @return 风险报告数据
     */
    public Map<String, Object> getRiskReport(String questionnaireId, String userId) {
        // 参数验证和清理
        if (questionnaireId == null || questionnaireId.trim().isEmpty()) {
            log.error("获取风险分析报告失败：问卷ID为空");
            throw new RuntimeException("问卷ID不能为空");
        }

        // 清理问卷ID（去除前后空格）
        final String cleanQuestionnaireId = questionnaireId.trim();
        final String cleanUserId = userId != null ? userId.trim() : null;

        try {
            log.debug("获取风险分析报告，问卷ID: {}, 用户ID: {}", cleanQuestionnaireId, cleanUserId);

            // 验证问卷是否存在
            Questionnaire questionnaire = questionnaireRepository.findById(cleanQuestionnaireId)
                    .orElseThrow(() -> {
                        log.error("问卷不存在，问卷ID: {}, 用户ID: {}", cleanQuestionnaireId, cleanUserId);
                        return new RuntimeException("问卷不存在，请确认问卷ID是否正确");
                    });

            // 验证用户权限（如果提供了用户ID）
            if (cleanUserId != null && !cleanUserId.isEmpty()) {
                if (!cleanUserId.equals(questionnaire.getUserId())) {
                    log.error("无权访问该问卷的报告，问卷ID: {}, 请求用户ID: {}, 问卷所属用户ID: {}",
                            cleanQuestionnaireId, cleanUserId, questionnaire.getUserId());
                    throw new RuntimeException("无权访问该问卷的报告");
                }
            }

            // 先尝试从数据库读取
            Optional<RiskReport> existingReport = riskReportRepository.findByQuestionnaireId(cleanQuestionnaireId);
            if (existingReport.isPresent()) {
                log.debug("从数据库读取风险报告，问卷ID: {}", cleanQuestionnaireId);
                return parseRiskReport(existingReport.get());
            }

            // 如果不存在，实时计算并保存
            log.info("风险报告不存在，实时计算并保存，问卷ID: {}", cleanQuestionnaireId);
            Map<String, Object> report = generateRiskReportData(questionnaire);

            // 保存到数据库
            saveRiskReport(cleanQuestionnaireId, report);

            log.info("风险报告生成成功，问卷ID: {}", cleanQuestionnaireId);
            return report;
        } catch (RuntimeException e) {
            log.error("获取风险分析报告失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("获取风险分析报告失败，问卷ID: {}, 用户ID: {}", cleanQuestionnaireId, cleanUserId, e);
            throw new RuntimeException("获取风险分析报告失败: " + e.getMessage());
        }
    }

    /**
     * 生成并保存风险报告（供外部调用，如问卷提交后）
     */
    @Transactional
    public void generateAndSaveRiskReport(Questionnaire questionnaire) {
        try {
            Map<String, Object> reportData = generateRiskReportData(questionnaire);
            saveRiskReport(questionnaire.getId(), reportData);
            log.info("风险报告生成并保存成功，问卷ID: {}", questionnaire.getId());
        } catch (Exception e) {
            log.error("生成并保存风险报告失败，问卷ID: {}", questionnaire.getId(), e);
            throw new RuntimeException("生成风险报告失败: " + e.getMessage(), e);
        }
    }

    /**
     * 生成风险报告数据
     */
    private Map<String, Object> generateRiskReportData(Questionnaire questionnaire) {
        Map<String, Object> report = new HashMap<>();

        // 整体风险
        Map<String, Object> overallRisk = new HashMap<>();
        Integer riskScore = questionnaire.getRiskScore();
        String riskLevel = questionnaire.getRiskLevel();

        // 处理空值情况
        if (riskScore == null) {
            riskScore = 0;
        }
        if (riskLevel == null || riskLevel.trim().isEmpty()) {
            riskLevel = "未评估";
        }

        overallRisk.put("score", riskScore);
        overallRisk.put("level", riskLevel);
        overallRisk.put("description", generateRiskDescription(riskScore));
        report.put("overallRisk", overallRisk);

        // 风险因子
        List<Map<String, Object>> riskFactors = generateRiskFactors(questionnaire);
        report.put("riskFactors", riskFactors);

        // 建议
        List<Map<String, Object>> recommendations = generateRecommendations(questionnaire);
        report.put("recommendations", recommendations);

        // 对比分析
        Map<String, Object> comparison = generateComparison(questionnaire);
        report.put("comparison", comparison);

        // 趋势分析
        Map<String, Object> trends = generateTrends(questionnaire);
        report.put("trends", trends);

        report.put("questionnaireId", questionnaire.getId());

        return report;
    }

    /**
     * 保存风险报告到数据库
     */
    @Transactional
    public void saveRiskReport(String questionnaireId, Map<String, Object> reportData) {
        try {
            // 检查是否已存在
            Optional<RiskReport> existing = riskReportRepository.findByQuestionnaireId(questionnaireId);
            RiskReport riskReport;

            if (existing.isPresent()) {
                // 更新现有报告
                riskReport = existing.get();
                log.debug("更新现有风险报告，问卷ID: {}", questionnaireId);
            } else {
                // 创建新报告
                riskReport = new RiskReport();
                riskReport.setQuestionnaireId(questionnaireId);
                log.debug("创建新风险报告，问卷ID: {}", questionnaireId);
            }

            // 保存各个字段（转换为JSON字符串）
            try {
                riskReport.setOverallRisk(objectMapper.writeValueAsString(reportData.get("overallRisk")));
                riskReport.setRiskFactors(objectMapper.writeValueAsString(reportData.get("riskFactors")));
                riskReport.setRecommendations(objectMapper.writeValueAsString(reportData.get("recommendations")));

                if (reportData.get("comparison") != null) {
                    riskReport.setComparison(objectMapper.writeValueAsString(reportData.get("comparison")));
                }

                if (reportData.get("trends") != null) {
                    riskReport.setTrends(objectMapper.writeValueAsString(reportData.get("trends")));
                }

                riskReportRepository.save(riskReport);
                log.info("风险报告保存成功，问卷ID: {}", questionnaireId);
            } catch (Exception e) {
                log.error("保存风险报告失败，问卷ID: {}", questionnaireId, e);
                // 不抛出异常，允许继续执行
            }
        } catch (Exception e) {
            log.error("保存风险报告到数据库失败，问卷ID: {}", questionnaireId, e);
            // 不抛出异常，允许继续执行（报告仍然可以返回）
        }
    }

    /**
     * 从数据库实体解析风险报告
     */
    private Map<String, Object> parseRiskReport(RiskReport riskReport) {
        Map<String, Object> report = new HashMap<>();

        try {
            report.put("questionnaireId", riskReport.getQuestionnaireId());

            // 解析JSON字段
            if (riskReport.getOverallRisk() != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> overallRisk = objectMapper.readValue(riskReport.getOverallRisk(), Map.class);
                report.put("overallRisk", overallRisk);
            }

            if (riskReport.getRiskFactors() != null) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> riskFactors = objectMapper.readValue(riskReport.getRiskFactors(), List.class);
                report.put("riskFactors", riskFactors);
            }

            if (riskReport.getRecommendations() != null) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> recommendations = objectMapper.readValue(riskReport.getRecommendations(), List.class);
                report.put("recommendations", recommendations);
            }

            if (riskReport.getComparison() != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> comparison = objectMapper.readValue(riskReport.getComparison(), Map.class);
                report.put("comparison", comparison);
            }

            if (riskReport.getTrends() != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> trends = objectMapper.readValue(riskReport.getTrends(), Map.class);
                report.put("trends", trends);
            }

            log.debug("成功解析风险报告，问卷ID: {}", riskReport.getQuestionnaireId());
        } catch (Exception e) {
            log.error("解析风险报告失败，问卷ID: {}", riskReport.getQuestionnaireId(), e);
            throw new RuntimeException("解析风险报告失败: " + e.getMessage());
        }

        return report;
    }

    /**
     * 获取个性化建议
     */
    public Map<String, Object> getPersonalizedRecommendations(String questionnaireId) {
        try {
            Questionnaire questionnaire = questionnaireRepository.findById(questionnaireId)
                    .orElseThrow(() -> new RuntimeException("问卷不存在"));

            Map<String, Object> result = new HashMap<>();
            result.put("questionnaireId", questionnaireId);

            // 详细建议
            List<Map<String, Object>> recommendations = generateDetailedRecommendations(questionnaire);
            result.put("recommendations", recommendations);

            // 健康目标
            List<Map<String, Object>> healthGoals = generateHealthGoals(questionnaire);
            result.put("healthGoals", healthGoals);

            return result;
        } catch (Exception e) {
            log.error("获取个性化建议失败", e);
            throw new RuntimeException("获取个性化建议失败: " + e.getMessage());
        }
    }

    /**
     * 生成风险描述
     */
    private String generateRiskDescription(Integer riskScore) {
        if (riskScore == null || riskScore == 0) {
            return "风险评估尚未完成，请先完成问卷评估";
        } else if (riskScore < 30) {
            return "1. 继续保持核心健康习惯：坚持规律运动、均衡饮食、压力管理和充足睡眠，巩固现有健康基础。\n" +
                    "\n" +
                    "2. 定期进行基础监测：建议每1-2年进行一次常规体检，关注血压、血脂、血糖等基础指标变化。\n" +
                    "\n" +
                    "3. 注意预防风险因素：尤其需关注工作压力与饮酒等潜在影响因素，避免这些因素随时间积累而推高风险。\n" +
                    "\n" +
                    "保持低风险状态是预防心血管疾病的基石，持续的健康意识与适度监测是长期维护健康的关键。";
        } else if (riskScore < 60) {
            return "1. 定期进行健康监测：建议每年进行一次心血管健康专项检查（包括血压、血脂、血糖等关键指标），建立个人健康档案以跟踪变化。\n" +
                    "\n" +
                    "2. 系统改善生活方式：重点从压力管理、规律运动、戒烟限酒、改善睡眠等可控环节入手，制定可持续的改善计划。\n" +
                    "\n" +
                    "3. 考虑进行专业评估：如有高血压前期或其他异常指标，可咨询医生进行更全面的风险评估，获取个性化指导。\n" +
                    "\n" +
                    "风险处于中等水平意味着您拥有充足的时间和机会通过积极干预来改变健康轨迹，现阶段正是采取行动、预防疾病的关键窗口期。";
        } else {
            return "1. 立即咨询专科医生：建议尽快就诊心内科或全科医学科，进行系统性评估（如血压、血脂、血糖、心电图等），并制定个性化的管理与干预方案。\n" +
                    "\n" +
                    "2. 必须启动生活方式干预：在医生指导下，优先且严格地控制吸烟、饮酒等明确有害行为，并学习管理压力、改善睡眠。\n" +
                    "\n" +
                    "3. 坚持规律随访与监测：慢性病管理与风险降低是一个长期过程，需遵医嘱定期复查，监测指标变化，并及时调整治疗方案。\n" +
                    "\n" +
                    "风险虽高，但绝大多数因素可通过积极、规范的管理得到有效控制。采取行动是降低未来风险、保护心血管健康的关键一步。";
        }
    }

    /**
     * 生成风险因子
     */
    private List<Map<String, Object>> generateRiskFactors(Questionnaire questionnaire) {
        List<Map<String, Object>> factors = new ArrayList<>();

        try {
            // 解析基本信息
            @SuppressWarnings("unchecked")
            Map<String, Object> basicInfo = objectMapper.readValue(questionnaire.getBasicInfo(), Map.class);

            // 年龄因子
            Integer age = (Integer) basicInfo.get("age");
            if (age != null) {
                Map<String, Object> ageFactor = new HashMap<>();
                ageFactor.put("name", "年龄");
                ageFactor.put("value", age + "岁");
                ageFactor.put("riskLevel", age >= 50 ? "高" : age >= 40 ? "中" : "低");
                ageFactor.put("contribution", calculateAgeContribution(age));
                factors.add(ageFactor);
            }

            // 性别因子
            String gender = (String) basicInfo.get("gender");
            if ("男".equals(gender)) {
                Map<String, Object> genderFactor = new HashMap<>();
                genderFactor.put("name", "性别");
                genderFactor.put("value", "男性");
                genderFactor.put("riskLevel", "中");
                genderFactor.put("contribution", 10);
                factors.add(genderFactor);
            }

            // 解析生活方式
            if (questionnaire.getLifestyle() != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> lifestyle = objectMapper.readValue(questionnaire.getLifestyle(), Map.class);
                String smoking = (String) lifestyle.get("smoking");

                if ("每天".equals(smoking)) {
                    Map<String, Object> smokingFactor = new HashMap<>();
                    smokingFactor.put("name", "吸烟");
                    smokingFactor.put("value", "每天");
                    smokingFactor.put("riskLevel", "高");
                    smokingFactor.put("contribution", 30);
                    factors.add(smokingFactor);
                }
            }

            // 解析新增字段
            if (questionnaire.getExercise() != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> exercise = objectMapper.readValue(questionnaire.getExercise(), Map.class);
                String level = (String) exercise.get("level");

                if ("不锻炼".equals(level)) {
                    Map<String, Object> exerciseFactor = new HashMap<>();
                    exerciseFactor.put("name", "缺乏运动");
                    exerciseFactor.put("value", "不锻炼");
                    exerciseFactor.put("riskLevel", "高");
                    exerciseFactor.put("contribution", 20);
                    factors.add(exerciseFactor);
                }
            }

            // 解析实验室检查指标
            if (questionnaire.getLabTests() != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> labTests = objectMapper.readValue(questionnaire.getLabTests(), Map.class);

                // LDL-C 风险因子
                if (labTests.get("ldlc") != null) {
                    Double ldlc = ((Number) labTests.get("ldlc")).doubleValue();
                    Map<String, Object> ldlcFactor = new HashMap<>();
                    ldlcFactor.put("name", "低密度脂蛋白胆固醇（LDL-C）");
                    ldlcFactor.put("value", String.format("%.2f mmol/L", ldlc));
                    if (ldlc >= 3.4) {
                        ldlcFactor.put("riskLevel", "高");
                        ldlcFactor.put("contribution", 25);
                    } else if (ldlc >= 2.6) {
                        ldlcFactor.put("riskLevel", "中");
                        ldlcFactor.put("contribution", 15);
                    } else {
                        ldlcFactor.put("riskLevel", "低");
                        ldlcFactor.put("contribution", 5);
                    }
                    ldlcFactor.put("standard", "正常<3.4mmol/L，高危<2.6mmol/L，极高危<1.8mmol/L");
                    factors.add(ldlcFactor);
                }

                // HDL-C 风险因子（过低增加风险）
                if (labTests.get("hdlc") != null) {
                    Double hdlc = ((Number) labTests.get("hdlc")).doubleValue();
                    String genderStr = (String) basicInfo.get("gender");
                    double threshold = "男".equals(genderStr) ? 1.0 : 1.3;

                    if (hdlc < threshold) {
                        Map<String, Object> hdlcFactor = new HashMap<>();
                        hdlcFactor.put("name", "高密度脂蛋白胆固醇（HDL-C）");
                        hdlcFactor.put("value", String.format("%.2f mmol/L（低于正常值）", hdlc));
                        hdlcFactor.put("riskLevel", hdlc < threshold * 0.7 ? "高" : "中");
                        hdlcFactor.put("contribution", hdlc < threshold * 0.7 ? 8 : 5);
                        hdlcFactor.put("standard", String.format("%s性正常值≥%.1fmmol/L", "男".equals(gender) ? "男" : "女", threshold));
                        factors.add(hdlcFactor);
                    }
                }

                // 血压风险因子
                if (labTests.get("systolicBloodPressure") != null || labTests.get("diastolicBloodPressure") != null) {
                    Integer sbp = labTests.get("systolicBloodPressure") != null ?
                                  ((Number) labTests.get("systolicBloodPressure")).intValue() : null;
                    Integer dbp = labTests.get("diastolicBloodPressure") != null ?
                                  ((Number) labTests.get("diastolicBloodPressure")).intValue() : null;

                    if (sbp != null && sbp >= 140) {
                        Map<String, Object> bpFactor = new HashMap<>();
                        bpFactor.put("name", "收缩压");
                        bpFactor.put("value", sbp + " mmHg（偏高）");
                        bpFactor.put("riskLevel", sbp >= 160 ? "高" : "中");
                        bpFactor.put("contribution", sbp >= 160 ? 6 : 4);
                        bpFactor.put("standard", "正常<140mmHg，合并糖尿病<130mmHg");
                        factors.add(bpFactor);
                    }

                    if (dbp != null && dbp >= 90) {
                        Map<String, Object> bpFactor = new HashMap<>();
                        bpFactor.put("name", "舒张压");
                        bpFactor.put("value", dbp + " mmHg（偏高）");
                        bpFactor.put("riskLevel", dbp >= 100 ? "高" : "中");
                        bpFactor.put("contribution", dbp >= 100 ? 6 : 4);
                        bpFactor.put("standard", "正常<90mmHg，合并糖尿病<80mmHg");
                        factors.add(bpFactor);
                    }
                }

                // 空腹血糖风险因子
                if (labTests.get("fastingGlucose") != null) {
                    Double fbg = ((Number) labTests.get("fastingGlucose")).doubleValue();
                    if (fbg >= 6.1) {
                        Map<String, Object> glucoseFactor = new HashMap<>();
                        glucoseFactor.put("name", "空腹血糖");
                        glucoseFactor.put("value", String.format("%.2f mmol/L（偏高）", fbg));
                        glucoseFactor.put("riskLevel", fbg >= 7.0 ? "高" : "中");
                        glucoseFactor.put("contribution", fbg >= 7.0 ? 8 : 5);
                        glucoseFactor.put("standard", "正常<6.1mmol/L");
                        factors.add(glucoseFactor);
                    }
                }

                // 肌钙蛋白风险因子（关键指标）
                if (labTests.get("troponinT") != null || labTests.get("troponinI") != null) {
                    Double troponin = labTests.get("troponinT") != null ?
                                     ((Number) labTests.get("troponinT")).doubleValue() :
                                     ((Number) labTests.get("troponinI")).doubleValue();
                    if (troponin >= 0.1) {
                        Map<String, Object> troponinFactor = new HashMap<>();
                        troponinFactor.put("name", "肌钙蛋白");
                        troponinFactor.put("value", String.format("%.3f ng/mL（升高）", troponin));
                        troponinFactor.put("riskLevel", troponin >= 0.5 ? "极高" : "高");
                        troponinFactor.put("contribution", troponin >= 0.5 ? 15 : 10);
                        troponinFactor.put("standard", "正常<0.1ng/mL，升高提示心肌损伤");
                        factors.add(troponinFactor);
                    }
                }

                // hs-CRP 风险因子
                if (labTests.get("hsCrp") != null) {
                    Double hsCrp = ((Number) labTests.get("hsCrp")).doubleValue();
                    if (hsCrp >= 3.0) {
                        Map<String, Object> crpFactor = new HashMap<>();
                        crpFactor.put("name", "超敏C反应蛋白（hs-CRP）");
                        crpFactor.put("value", String.format("%.2f mg/L（偏高）", hsCrp));
                        crpFactor.put("riskLevel", hsCrp >= 10 ? "高" : "中");
                        crpFactor.put("contribution", hsCrp >= 10 ? 6 : 4);
                        crpFactor.put("standard", "正常<3mg/L，理想<1mg/L");
                        factors.add(crpFactor);
                    }
                }

                // 血管狭窄风险因子
                if (labTests.get("stenosisPercentage") != null) {
                    Integer stenosis = ((Number) labTests.get("stenosisPercentage")).intValue();
                    if (stenosis >= 30) {
                        Map<String, Object> stenosisFactor = new HashMap<>();
                        stenosisFactor.put("name", "冠状动脉狭窄");
                        stenosisFactor.put("value", stenosis + "%");
                        stenosisFactor.put("riskLevel", stenosis >= 70 ? "高" : stenosis >= 50 ? "中高" : "中");
                        stenosisFactor.put("contribution", stenosis >= 70 ? 10 : stenosis >= 50 ? 7 : 4);
                        stenosisFactor.put("standard", "轻度<50%，中度50-70%，重度≥70%");
                        factors.add(stenosisFactor);
                    }
                }
            }

        } catch (Exception e) {
            log.error("解析问卷数据失败", e);
        }

        return factors;
    }

    /**
     * 生成建议
     */
    private List<Map<String, Object>> generateRecommendations(Questionnaire questionnaire) {
        List<Map<String, Object>> recommendations = new ArrayList<>();

        // 基于风险等级生成建议
        if ("高风险".equals(questionnaire.getRiskLevel())) {
            Map<String, Object> rec = new HashMap<>();
            rec.put("category", "医疗建议");
            rec.put("title", "立即就医咨询");
            rec.put("description", "1.  立即咨询专科医生：建议尽快就诊心内科或全科医学科，开展全面系统性评估，涵盖血压、血脂、血糖、心电图等关键项目，明确当前心血管风险等级，同步制定针对性个性化健康管理与干预方案。\n" +
                    "\n" +
                    "2.  必须启动生活方式干预：在医生专业指导下，优先严格管控高危行为，彻底戒烟、严格限酒，同时科学调节工作生活压力、改善睡眠质量，搭配规律运动与低盐低脂饮食，筑牢健康防线。\n" +
                    "\n" +
                    "3.  坚持规律随访与监测：慢性病管控与心血管风险降低是长期过程，需严格遵医嘱定期复查，持续监测核心指标波动，根据身体状况与指标变化及时调整优化治疗方案。\n" +
                    "\n" +
                    "风险虽高，但绝大多数可控因素均可通过积极科学、规范到位的管理得到有效控制。及时采取行动是降低未来健康风险、守护心血管健康的关键一步，更是预防心梗、脑梗等严重心血管事件的核心举措。");
            rec.put("priority", "高");
            rec.put("actionable", true);
            recommendations.add(rec);
        } else if ("中风险".equals(questionnaire.getRiskLevel())) {
            Map<String, Object> rec = new HashMap<>();
            rec.put("category", "健康管理建议");
            rec.put("title", "系统改善健康状况");
            rec.put("description", "1.  定期进行健康监测：建议每年完成一次心血管健康专项检查，重点筛查血压、血脂、血糖等核心指标，同步建立个人健康档案，持续跟踪指标变化，为健康干预提供精准依据。\n" +
                    "\n" +
                    "2.  系统改善生活方式：从可控关键环节入手，做好科学压力管理、坚持规律运动、严格戒烟限酒、保障优质睡眠，搭配均衡饮食，制定贴合自身、易坚持的可持续改善计划。\n" +
                    "\n" +
                    "3.  考虑进行专业评估：若存在高血压前期或其他指标异常情况，及时咨询心内科专业医生做全面心血管风险评估，获取个性化干预指导，提前规避潜在隐患。\n" +
                    "\n" +
                    "风险处于中等水平意味着你拥有充足的时间和机会通过积极干预扭转健康轨迹，现阶段正是主动采取行动、阻断心血管疾病发生发展的关键窗口期。");
            rec.put("priority", "中");
            rec.put("actionable", true);
            recommendations.add(rec);
        } else if ("低风险".equals(questionnaire.getRiskLevel())) {
            Map<String, Object> rec = new HashMap<>();
            rec.put("category", "健康维护建议");
            rec.put("title", "保持健康生活方式");
            rec.put("description", "1.  继续保持核心健康习惯：坚持规律运动（每周不少于 150 分钟中等强度运动为宜）、均衡饮食（优先摄入蔬果、全谷物与优质蛋白，减少高油高盐高糖）、科学压力管理（通过冥想、深呼吸等方式调节）和充足睡眠（每日保证 7-8 小时），扎实巩固现有健康基础。\n" +
                    "\n" +
                    "2.  定期进行基础监测：建议每 1-2 年完成一次常规体检，重点关注血压、血脂、血糖等核心指标波动，这类指标是心血管健康的重要参考，一旦出现异常需及时干预调整。\n" +
                    "\n" +
                    "3.  注意预防风险因素：尤其需重视工作长期高压、过量饮酒等潜在诱因，这类因素易随时间积累损伤血管，同时避免久坐、熬夜等不良习惯，从源头降低风险隐患。\n" +
                    "\n" +
                    "保持低风险状态是预防心血管疾病的基石，持续的健康意识搭配适度健康监测，是长期维护心血管健康、远离冠心病等疾病的关键所在。");
            rec.put("priority", "低");
            rec.put("actionable", true);
            recommendations.add(rec);
        }


        // 基于具体因素生成建议
        try {
            // 解析基本信息（用于后续使用）
            @SuppressWarnings("unchecked")
            Map<String, Object> basicInfo = objectMapper.readValue(questionnaire.getBasicInfo(), Map.class);
            if (questionnaire.getLifestyle() != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> lifestyle = objectMapper.readValue(questionnaire.getLifestyle(), Map.class);
                String smoking = (String) lifestyle.get("smoking");

                if ("每天".equals(smoking)) {
                    Map<String, Object> rec = new HashMap<>();
                    rec.put("category", "合理的生活方式");
                    rec.put("title", "戒烟,戒酒,改善睡眠等");
                    rec.put("description", "立即戒烟,戒酒,改善睡眠、控制饮食以及多锻炼等可显著降低心血管疾病风险");
                    rec.put("priority", "高");
                    rec.put("actionable", true);
                    recommendations.add(rec);
                }
            }


            if (questionnaire.getExercise() != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> exercise = objectMapper.readValue(questionnaire.getExercise(), Map.class);
                String level = (String) exercise.get("level");

                if ("不锻炼".equals(level)) {
                    Map<String, Object> rec = new HashMap<>();
                    rec.put("category", "运动");
                    rec.put("title", "增加运动");
                    rec.put("description", "建议每周进行至少150分钟中等强度运动");
                    rec.put("priority", "中");
                    rec.put("actionable", true);
                    recommendations.add(rec);
                }
            }

            // 基于实验室检查指标生成建议
            if (questionnaire.getLabTests() != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> labTests = objectMapper.readValue(questionnaire.getLabTests(), Map.class);

                // LDL-C 建议
                if (labTests.get("ldlc") != null) {
                    Double ldlc = ((Number) labTests.get("ldlc")).doubleValue();
                    if (ldlc >= 3.4) {
                        Map<String, Object> rec = new HashMap<>();
                        rec.put("category", "血脂管理");
                        rec.put("title", "降低LDL-C（坏胆固醇）");
                        rec.put("description", String.format("您的LDL-C为%.2fmmol/L，超过正常值3.4mmol/L。建议：1) 低脂饮食；2) 规律运动；3) 必要时药物治疗", ldlc));
                        rec.put("priority", "高");
                        rec.put("actionable", true);
                        rec.put("target", "目标：<3.4mmol/L（一般人群）或<2.6mmol/L（高危人群）");
                        recommendations.add(rec);
                    }
                }

                // HDL-C 建议
                if (labTests.get("hdlc") != null) {
                    String genderStr = (String) basicInfo.get("gender");
                    double threshold = "男".equals(genderStr) ? 1.0 : 1.3;
                    Double hdlc = ((Number) labTests.get("hdlc")).doubleValue();

                    if (hdlc < threshold) {
                        Map<String, Object> rec = new HashMap<>();
                        rec.put("category", "血脂管理");
                        rec.put("title", "提高HDL-C（好胆固醇）");
                        rec.put("description", String.format("您的HDL-C为%.2fmmol/L，低于正常值%.1fmmol/L。建议：1) 有氧运动；2) 适量坚果；3) 戒烟限酒", hdlc, threshold));
                        rec.put("priority", "中");
                        rec.put("actionable", true);
                        rec.put("target", String.format("目标：≥%.1fmmol/L", threshold));
                        recommendations.add(rec);
                    }
                }

                // 血压建议
                if (labTests.get("systolicBloodPressure") != null || labTests.get("diastolicBloodPressure") != null) {
                    Integer sbp = labTests.get("systolicBloodPressure") != null ?
                                  ((Number) labTests.get("systolicBloodPressure")).intValue() : null;
                    Integer dbp = labTests.get("diastolicBloodPressure") != null ?
                                  ((Number) labTests.get("diastolicBloodPressure")).intValue() : null;

                    boolean hasHighBP = (sbp != null && sbp >= 140) || (dbp != null && dbp >= 90);
                    if (hasHighBP) {
                        Map<String, Object> rec = new HashMap<>();
                        rec.put("category", "血压管理");
                        rec.put("title", "控制血压");
                        rec.put("description", String.format("您的血压%s，建议：1) 低盐饮食（<6g/天）；2) 规律运动；3) 控制体重；4) 必要时药物治疗",
                            (sbp != null && dbp != null) ? sbp + "/" + dbp + "mmHg" : (sbp != null ? "收缩压" + sbp + "mmHg" : "舒张压" + dbp + "mmHg")));
                        rec.put("priority", "高");
                        rec.put("actionable", true);
                        rec.put("target", "目标：<140/90mmHg（一般人群）或<130/80mmHg（合并糖尿病）");
                        recommendations.add(rec);
                    }
                }

                // 血糖建议
                if (labTests.get("fastingGlucose") != null) {
                    Double fbg = ((Number) labTests.get("fastingGlucose")).doubleValue();
                    if (fbg >= 6.1) {
                        Map<String, Object> rec = new HashMap<>();
                        rec.put("category", "血糖管理");
                        rec.put("title", fbg >= 7.0 ? "控制糖尿病" : "预防糖尿病");
                        rec.put("description", String.format("您的空腹血糖为%.2fmmol/L，%s。建议：1) 控制饮食；2) 规律运动；3) 监测血糖；4) 必要时药物治疗",
                            fbg, fbg >= 7.0 ? "已达到糖尿病标准" : "超过正常值"));
                        rec.put("priority", "高");
                        rec.put("actionable", true);
                        rec.put("target", "目标：<6.1mmol/L");
                        recommendations.add(rec);
                    }
                }

                // 肌钙蛋白建议（关键）
                if (labTests.get("troponinT") != null || labTests.get("troponinI") != null) {
                    Double troponin = labTests.get("troponinT") != null ?
                                     ((Number) labTests.get("troponinT")).doubleValue() :
                                     ((Number) labTests.get("troponinI")).doubleValue();
                    if (troponin >= 0.1) {
                        Map<String, Object> rec = new HashMap<>();
                        rec.put("category", "紧急医疗");
                        rec.put("title", "立即就医");
                        rec.put("description", String.format("您的肌钙蛋白为%.3fng/mL，提示心肌损伤。建议立即就医进行专业评估，排除急性心肌梗死", troponin));
                        rec.put("priority", "极高");
                        rec.put("actionable", true);
                        rec.put("urgent", true);
                        recommendations.add(rec);
                    }
                }

                // hs-CRP 建议
                if (labTests.get("hsCrp") != null) {
                    Double hsCrp = ((Number) labTests.get("hsCrp")).doubleValue();
                    if (hsCrp >= 3.0) {
                        Map<String, Object> rec = new HashMap<>();
                        rec.put("category", "炎症管理");
                        rec.put("title", "降低炎症水平");
                        rec.put("description", String.format("您的hs-CRP为%.2fmg/L，提示血管炎症。建议：1) 抗炎饮食；2) 规律运动；3) 控制体重；4) 必要时药物治疗", hsCrp));
                        rec.put("priority", "中");
                        rec.put("actionable", true);
                        rec.put("target", "目标：<3mg/L，理想<1mg/L");
                        recommendations.add(rec);
                    }
                }
            }
        } catch (Exception e) {
            log.error("解析问卷数据失败", e);
        }

        return recommendations;
    }

    /**
     * 生成对比分析
     */
    private Map<String, Object> generateComparison(Questionnaire questionnaire) {
        Map<String, Object> comparison = new HashMap<>();

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> basicInfo = objectMapper.readValue(questionnaire.getBasicInfo(), Map.class);
            Integer age = (Integer) basicInfo.get("age");
            String gender = (String) basicInfo.get("gender");

            // 年龄组对比
            String ageGroup = getAgeGroup(age);
            comparison.put("ageGroup", ageGroup + "人群平均风险：60分");

            // 性别组对比
            comparison.put("genderGroup", ("男".equals(gender) ? "男性" : "女性") + "平均风险：65分");

            // 生活方式组对比
            comparison.put("lifestyleGroup", "相似生活方式人群平均风险：70分");

        } catch (Exception e) {
            log.error("生成对比分析失败", e);
        }

        return comparison;
    }

    /**
     * 生成趋势分析
     */
    private Map<String, Object> generateTrends(Questionnaire questionnaire) {
        Map<String, Object> trends = new HashMap<>();

        // TODO: 实现趋势分析逻辑，需要历史数据
        trends.put("previousScore", null);
        trends.put("change", 0);
        trends.put("trend", "首次评估");

        return trends;
    }

    /**
     * 生成详细建议
     */
    private List<Map<String, Object>> generateDetailedRecommendations(Questionnaire questionnaire) {
        List<Map<String, Object>> recommendations = new ArrayList<>();

        // 戒烟计划
        Map<String, Object> quitSmoking = new HashMap<>();
        quitSmoking.put("id", "quit_smoking_001");
        quitSmoking.put("category", "生活方式");
        quitSmoking.put("title", "戒烟计划");
        quitSmoking.put("description", "制定详细的戒烟计划，寻求专业帮助");
        quitSmoking.put("priority", "高");
        quitSmoking.put("difficulty", "中");
        quitSmoking.put("estimatedTime", "3-6个月");
        quitSmoking.put("benefits", List.of("降低心血管疾病风险30%", "改善肺功能", "提高生活质量"));
        quitSmoking.put("steps", List.of("设定戒烟日期", "寻求医生指导", "使用戒烟辅助工具"));
        recommendations.add(quitSmoking);

        return recommendations;
    }

    /**
     * 生成健康目标
     */
    private List<Map<String, Object>> generateHealthGoals(Questionnaire questionnaire) {
        List<Map<String, Object>> goals = new ArrayList<>();

        Map<String, Object> bloodPressureGoal = new HashMap<>();
        bloodPressureGoal.put("goal", "降低血压");
        bloodPressureGoal.put("target", "< 140/90 mmHg");
        bloodPressureGoal.put("timeline", "3个月");
        bloodPressureGoal.put("progress", 0);
        goals.add(bloodPressureGoal);

        return goals;
    }

    /**
     * 计算年龄贡献度
     */
    private int calculateAgeContribution(int age) {
        if (age >= 60) return 40;
        if (age >= 50) return 30;
        if (age >= 40) return 20;
        return 10;
    }

    /**
     * 获取年龄组
     */
    private String getAgeGroup(int age) {
        if (age < 30) return "30岁以下";
        if (age < 40) return "30-39岁";
        if (age < 50) return "40-49岁";
        if (age < 60) return "50-59岁";
        return "60岁以上";
    }

    /**
     * 获取用户历史风险评估报告列表
     *
     * @param userId 用户ID
     * @param page 页码（从1开始）
     * @param limit 每页数量
     * @param sort 排序方式，"desc"或"asc"
     * @return 历史报告列表
     */
    public Map<String, Object> getHistoryReports(String userId, int page, int limit, String sort) {
        try {
            // 参数验证
            if (page < 1) page = 1;
            if (limit < 1) limit = 10;
            if (limit > 50) limit = 50; // 限制最大每页数量

            // 构建分页和排序
            Sort.Direction direction = "asc".equalsIgnoreCase(sort) ? Sort.Direction.ASC : Sort.Direction.DESC;
            Pageable pageable = PageRequest.of(page - 1, limit, Sort.by(direction, "createdAt"));

            // 查询用户的问卷列表
            Page<Questionnaire> questionnairePage = questionnaireRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);

            List<Map<String, Object>> reportList = new ArrayList<>();

            // 遍历问卷，获取对应的报告
            for (Questionnaire questionnaire : questionnairePage.getContent()) {
                Map<String, Object> reportItem = new HashMap<>();
                reportItem.put("questionnaireId", questionnaire.getId());
                reportItem.put("riskScore", questionnaire.getRiskScore());
                reportItem.put("riskLevel", questionnaire.getRiskLevel());
                reportItem.put("createdAt", questionnaire.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

                // 尝试获取详细报告
                Optional<RiskReport> riskReport = riskReportRepository.findByQuestionnaireId(questionnaire.getId());
                if (riskReport.isPresent()) {
                    try {
                        Map<String, Object> fullReport = parseRiskReport(riskReport.get());
                        reportItem.put("overallRisk", fullReport.get("overallRisk"));

                        // 提取主要风险因子（前3个）
                        @SuppressWarnings("unchecked")
                        List<Map<String, Object>> allFactors = (List<Map<String, Object>>) fullReport.get("riskFactors");
                        if (allFactors != null && !allFactors.isEmpty()) {
                            List<Map<String, Object>> mainFactors = allFactors.stream()
                                    .sorted((a, b) -> {
                                        Integer contribA = (Integer) a.get("contribution");
                                        Integer contribB = (Integer) b.get("contribution");
                                        return (contribB != null ? contribB : 0) - (contribA != null ? contribA : 0);
                                    })
                                    .limit(3)
                                    .collect(Collectors.toList());
                            reportItem.put("mainRiskFactors", mainFactors);
                        } else {
                            reportItem.put("mainRiskFactors", new ArrayList<>());
                        }

                        reportItem.put("hasFullReport", true);
                    } catch (Exception e) {
                        log.warn("解析报告失败，问卷ID: {}", questionnaire.getId(), e);
                        reportItem.put("hasFullReport", false);
                        reportItem.put("mainRiskFactors", new ArrayList<>());
                    }
                } else {
                    // 报告不存在，只返回基本信息
                    reportItem.put("hasFullReport", false);
                    reportItem.put("mainRiskFactors", new ArrayList<>());

                    // 构建基本的整体风险信息
                    Map<String, Object> basicOverallRisk = new HashMap<>();
                    basicOverallRisk.put("score", questionnaire.getRiskScore());
                    basicOverallRisk.put("level", questionnaire.getRiskLevel());
                    basicOverallRisk.put("description", generateRiskDescription(questionnaire.getRiskScore()));
                    reportItem.put("overallRisk", basicOverallRisk);
                }

                reportList.add(reportItem);
            }

            // 构建响应
            Map<String, Object> result = new HashMap<>();
            result.put("list", reportList);
            result.put("total", questionnairePage.getTotalElements());
            result.put("page", page);
            result.put("limit", limit);
            result.put("totalPages", questionnairePage.getTotalPages());

            log.info("获取历史报告列表成功，用户ID: {}, 总数: {}", userId, questionnairePage.getTotalElements());
            return result;
        } catch (Exception e) {
            log.error("获取历史报告列表失败，用户ID: {}", userId, e);
            throw new RuntimeException("获取历史报告列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取报告统计信息
     *
     * @param userId 用户ID
     * @return 统计信息
     */
    public Map<String, Object> getReportStatistics(String userId) {
        try {
            Map<String, Object> statistics = new HashMap<>();

            // 获取用户所有问卷
            List<Questionnaire> allQuestionnaires = questionnaireRepository.findByUserIdOrderByCreatedAtDesc(
                    userId, PageRequest.of(0, 100)).getContent();

            if (allQuestionnaires.isEmpty()) {
                statistics.put("totalReports", 0);
                statistics.put("latestReport", null);
                statistics.put("previousReport", null);
                statistics.put("trend", null);
                statistics.put("averageRiskScore", null);
                statistics.put("riskDistribution", new HashMap<>());
                statistics.put("lastAssessmentDate", null);
                statistics.put("nextAssessmentDate", null);
                return statistics;
            }

            // 报告总数
            long totalReports = riskReportRepository.countByUserId(userId);
            statistics.put("totalReports", totalReports);

            // 最近一次报告
            Questionnaire latestQuestionnaire = allQuestionnaires.get(0);
            Map<String, Object> latestReport = buildReportSummary(latestQuestionnaire);
            statistics.put("latestReport", latestReport);

            // 上一次报告（用于趋势对比）
            Map<String, Object> previousReport = null;
            if (allQuestionnaires.size() > 1) {
                Questionnaire previousQuestionnaire = allQuestionnaires.get(1);
                previousReport = buildReportSummary(previousQuestionnaire);
            }
            statistics.put("previousReport", previousReport);

            // 趋势分析
            Map<String, Object> trend = calculateTrend(latestQuestionnaire,
                    previousReport != null ? allQuestionnaires.get(1) : null);
            statistics.put("trend", trend);

            // 平均风险分数
            Double averageRiskScore = questionnaireRepository.calculateAverageRiskScoreByUserId(userId);
            statistics.put("averageRiskScore", averageRiskScore != null ?
                    Math.round(averageRiskScore * 10.0) / 10.0 : null);

            // 风险分布
            Map<String, Long> riskDistribution = allQuestionnaires.stream()
                    .filter(q -> q.getRiskLevel() != null)
                    .collect(Collectors.groupingBy(
                            Questionnaire::getRiskLevel,
                            Collectors.counting()
                    ));
            statistics.put("riskDistribution", riskDistribution);

            // 最近评估日期和下次评估日期
            LocalDateTime lastAssessment = latestQuestionnaire.getCreatedAt();
            statistics.put("lastAssessmentDate", lastAssessment.toLocalDate().toString());
            statistics.put("nextAssessmentDate", lastAssessment.toLocalDate().plusMonths(6).toString());

            log.info("获取报告统计信息成功，用户ID: {}", userId);
            return statistics;
        } catch (Exception e) {
            log.error("获取报告统计信息失败，用户ID: {}", userId, e);
            throw new RuntimeException("获取报告统计信息失败: " + e.getMessage());
        }
    }

    /**
     * 构建报告摘要
     */
    private Map<String, Object> buildReportSummary(Questionnaire questionnaire) {
        Map<String, Object> summary = new HashMap<>();
        summary.put("questionnaireId", questionnaire.getId());
        summary.put("riskScore", questionnaire.getRiskScore());
        summary.put("riskLevel", questionnaire.getRiskLevel());
        summary.put("createdAt", questionnaire.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        return summary;
    }

    /**
     * 计算趋势
     */
    private Map<String, Object> calculateTrend(Questionnaire latest, Questionnaire previous) {
        Map<String, Object> trend = new HashMap<>();

        if (previous == null || latest.getRiskScore() == null || previous.getRiskScore() == null) {
            trend.put("scoreChange", 0);
            trend.put("levelChange", "no_change");
            trend.put("description", "首次评估，暂无对比数据");
            return trend;
        }

        int scoreChange = latest.getRiskScore() - previous.getRiskScore();
        trend.put("scoreChange", scoreChange);

        // 判断等级变化
        String levelChange;
        if (scoreChange < -5) {
            levelChange = "improved";
        } else if (scoreChange > 5) {
            levelChange = "worsened";
        } else {
            levelChange = "stable";
        }
        trend.put("levelChange", levelChange);

        // 生成描述
        String description;
        if (scoreChange < -5) {
            description = String.format("风险分数下降%d分，风险有所改善", Math.abs(scoreChange));
        } else if (scoreChange > 5) {
            description = String.format("风险分数上升%d分，需要关注", scoreChange);
        } else {
            description = "风险分数变化不大，保持当前状态";
        }
        trend.put("description", description);

        return trend;
    }

    /**
     * 获取历史总体数据分析统计
     *
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @param gender 性别筛选（可选，"男"或"女"）
     * @param ageRange 年龄范围筛选（可选，格式："20-30"）
     * @return 统计数据
     */
    public Map<String, Object> getDataStatistics(String startDate, String endDate, String gender, String ageRange) {
        try {
            // 1. 查询所有问卷（或按日期筛选）
            List<Questionnaire> allQuestionnaires = questionnaireRepository.findAll();

            // 2. 应用筛选条件
            List<Questionnaire> filteredQuestionnaires = filterQuestionnaires(allQuestionnaires, startDate, endDate, gender, ageRange);

            // 3. 统计总体信息
            Map<String, Object> statistics = new HashMap<>();
            statistics.put("totalCount", filteredQuestionnaires.size());

            // 4. 筛选有效数据（有实验室检查指标的问卷）
            List<Questionnaire> validQuestionnaires = filteredQuestionnaires.stream()
                    .filter(q -> q.getLabTests() != null && !q.getLabTests().trim().isEmpty())
                    .collect(Collectors.toList());
            statistics.put("validCount", validQuestionnaires.size());

            // 5. 计算平均风险分数
            double averageRiskScore = validQuestionnaires.stream()
                    .filter(q -> q.getRiskScore() != null)
                    .mapToInt(Questionnaire::getRiskScore)
                    .average()
                    .orElse(0.0);
            statistics.put("averageRiskScore", Math.round(averageRiskScore * 10.0) / 10.0);

            // 6. 统计实验室检查指标
            Map<String, Object> labTestsStats = calculateLabTestsStatistics(validQuestionnaires);
            statistics.put("labTests", labTestsStats);

            // 7. 统计冠状动脉病变
            Map<String, Object> coronaryLesionStats = calculateCoronaryLesionStatistics(validQuestionnaires);
            statistics.put("coronaryLesion", coronaryLesionStats);

            log.info("获取数据分析统计成功，总问卷数: {}, 有效问卷数: {}",
                    filteredQuestionnaires.size(), validQuestionnaires.size());
            return statistics;
        } catch (Exception e) {
            log.error("获取数据分析统计失败", e);
            throw new RuntimeException("获取数据分析统计失败: " + e.getMessage());
        }
    }

    /**
     * 筛选问卷
     */
    private List<Questionnaire> filterQuestionnaires(List<Questionnaire> questionnaires,
                                                      String startDate, String endDate,
                                                      String gender, String ageRange) {
        return questionnaires.stream()
                .filter(q -> {
                    // 日期筛选
                    if (startDate != null && !startDate.trim().isEmpty()) {
                        LocalDate start = LocalDate.parse(startDate);
                        if (q.getCreatedAt().toLocalDate().isBefore(start)) {
                            return false;
                        }
                    }
                    if (endDate != null && !endDate.trim().isEmpty()) {
                        LocalDate end = LocalDate.parse(endDate);
                        if (q.getCreatedAt().toLocalDate().isAfter(end)) {
                            return false;
                        }
                    }

                    // 性别筛选
                    if (gender != null && !gender.trim().isEmpty()) {
                        try {
                            @SuppressWarnings("unchecked")
                            Map<String, Object> basicInfo = objectMapper.readValue(q.getBasicInfo(), Map.class);
                            String qGender = (String) basicInfo.get("gender");
                            if (!gender.equals(qGender)) {
                                return false;
                            }
                        } catch (Exception e) {
                            log.warn("解析基本信息失败，问卷ID: {}", q.getId(), e);
                            return false;
                        }
                    }

                    // 年龄范围筛选
                    if (ageRange != null && !ageRange.trim().isEmpty()) {
                        try {
                            @SuppressWarnings("unchecked")
                            Map<String, Object> basicInfo = objectMapper.readValue(q.getBasicInfo(), Map.class);
                            Integer age = (Integer) basicInfo.get("age");
                            if (age == null) {
                                return false;
                            }

                            String[] range = ageRange.split("-");
                            if (range.length == 2) {
                                int minAge = Integer.parseInt(range[0].trim());
                                int maxAge = Integer.parseInt(range[1].trim());
                                if (age < minAge || age > maxAge) {
                                    return false;
                                }
                            }
                        } catch (Exception e) {
                            log.warn("解析年龄失败，问卷ID: {}", q.getId(), e);
                            return false;
                        }
                    }

                    return true;
                })
                .collect(Collectors.toList());
    }

    /**
     * 计算实验室检查指标统计
     */
    private Map<String, Object> calculateLabTestsStatistics(List<Questionnaire> questionnaires) {
        Map<String, Object> labTestsStats = new HashMap<>();

        // 总胆固醇 (TC)
        labTestsStats.put("totalCholesterol", calculateIndicatorStatistics(questionnaires, "totalCholesterol",
                5.2, 6.2, null, null, false));

        // 低密度脂蛋白 (LDL-C)
        labTestsStats.put("ldlc", calculateIndicatorStatistics(questionnaires, "ldlc",
                3.4, 4.1, null, null, false));

        // 高密度脂蛋白 (HDL-C) - 需要根据性别判断
        labTestsStats.put("hdlc", calculateHDLcStatistics(questionnaires));

        // 甘油三酯 (TG)
        labTestsStats.put("triglycerides", calculateIndicatorStatistics(questionnaires, "triglycerides",
                1.7, 2.3, null, null, false));

        // 空腹血糖 (FBG)
        labTestsStats.put("fastingGlucose", calculateIndicatorStatistics(questionnaires, "fastingGlucose",
                6.1, 7.0, null, null, false));

        // 糖化血红蛋白 (HbA1c)
        labTestsStats.put("hba1c", calculateIndicatorStatistics(questionnaires, "hba1c",
                6.5, 7.0, null, null, false));

        return labTestsStats;
    }

    /**
     * 计算单个指标统计（通用方法）
     */
    private Map<String, Object> calculateIndicatorStatistics(List<Questionnaire> questionnaires,
                                                              String indicatorKey,
                                                              double normalThreshold,
                                                              double mediumThreshold,
                                                              Double minNormal,
                                                              Double maxNormal,
                                                              boolean higherIsBetter) {
        Map<String, Object> stats = new HashMap<>();

        List<Double> values = new ArrayList<>();
        for (Questionnaire q : questionnaires) {
            try {
                if (q.getLabTests() == null || q.getLabTests().trim().isEmpty()) {
                    continue;
                }

                @SuppressWarnings("unchecked")
                Map<String, Object> labTests = objectMapper.readValue(q.getLabTests(), Map.class);
                Object valueObj = labTests.get(indicatorKey);

                if (valueObj != null) {
                    double value;
                    if (valueObj instanceof Number) {
                        value = ((Number) valueObj).doubleValue();
                    } else if (valueObj instanceof String) {
                        value = Double.parseDouble((String) valueObj);
                    } else {
                        continue;
                    }

                    // 验证值的合理性（排除异常值）
                    if (value > 0 && value < 1000) { // 根据指标调整范围
                        values.add(value);
                    }
                }
            } catch (Exception e) {
                log.debug("解析指标 {} 失败，问卷ID: {}", indicatorKey, q.getId(), e);
            }
        }

        if (values.isEmpty()) {
            stats.put("average", 0.0);
            stats.put("distribution", Map.of("normal", 0, "abnormal", 0));
            stats.put("riskDistribution", Map.of("low", 0, "medium", 0, "high", 0));
            return stats;
        }

        // 计算平均值
        double average = values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        stats.put("average", Math.round(average * 10.0) / 10.0);

        // 计算正常/异常分布
        long normalCount = values.stream()
                .filter(v -> v < normalThreshold)
                .count();
        long abnormalCount = values.size() - normalCount;

        int normalPercent = (int) Math.round((normalCount * 100.0) / values.size());
        int abnormalPercent = 100 - normalPercent;

        Map<String, Integer> distribution = new HashMap<>();
        distribution.put("normal", normalPercent);
        distribution.put("abnormal", abnormalPercent);
        stats.put("distribution", distribution);

        // 计算风险分布
        long lowRiskCount = values.stream()
                .filter(v -> v < normalThreshold)
                .count();
        long mediumRiskCount = values.stream()
                .filter(v -> v >= normalThreshold && v < mediumThreshold)
                .count();
        long highRiskCount = values.size() - lowRiskCount - mediumRiskCount;

        int lowPercent = (int) Math.round((lowRiskCount * 100.0) / values.size());
        int mediumPercent = (int) Math.round((mediumRiskCount * 100.0) / values.size());
        int highPercent = 100 - lowPercent - mediumPercent;

        Map<String, Integer> riskDistribution = new HashMap<>();
        riskDistribution.put("low", lowPercent);
        riskDistribution.put("medium", mediumPercent);
        riskDistribution.put("high", highPercent);
        stats.put("riskDistribution", riskDistribution);

        return stats;
    }

    /**
     * 计算高密度脂蛋白统计（需要根据性别判断）
     */
    private Map<String, Object> calculateHDLcStatistics(List<Questionnaire> questionnaires) {
        Map<String, Object> stats = new HashMap<>();

        List<Double> maleValues = new ArrayList<>();
        List<Double> femaleValues = new ArrayList<>();

        for (Questionnaire q : questionnaires) {
            try {
                if (q.getLabTests() == null || q.getLabTests().trim().isEmpty()) {
                    continue;
                }

                // 获取性别
                @SuppressWarnings("unchecked")
                Map<String, Object> basicInfo = objectMapper.readValue(q.getBasicInfo(), Map.class);
                String gender = (String) basicInfo.get("gender");

                // 获取 HDL-C 值
                @SuppressWarnings("unchecked")
                Map<String, Object> labTests = objectMapper.readValue(q.getLabTests(), Map.class);
                Object valueObj = labTests.get("hdlc");

                if (valueObj != null) {
                    double value;
                    if (valueObj instanceof Number) {
                        value = ((Number) valueObj).doubleValue();
                    } else if (valueObj instanceof String) {
                        value = Double.parseDouble((String) valueObj);
                    } else {
                        continue;
                    }

                    if (value > 0 && value < 10) {
                        if ("男".equals(gender)) {
                            maleValues.add(value);
                        } else if ("女".equals(gender)) {
                            femaleValues.add(value);
                        }
                    }
                }
            } catch (Exception e) {
                log.debug("解析 HDL-C 失败，问卷ID: {}", q.getId(), e);
            }
        }

        List<Double> allValues = new ArrayList<>();
        allValues.addAll(maleValues);
        allValues.addAll(femaleValues);

        if (allValues.isEmpty()) {
            stats.put("average", 0.0);
            stats.put("distribution", Map.of("normal", 0, "abnormal", 0));
            stats.put("riskDistribution", Map.of("low", 0, "medium", 0, "high", 0));
            return stats;
        }

        // 计算平均值
        double average = allValues.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        stats.put("average", Math.round(average * 10.0) / 10.0);

        // 计算正常/异常分布（需要根据性别判断）
        int normalCount = 0;
        for (Questionnaire q : questionnaires) {
            try {
                if (q.getLabTests() == null || q.getLabTests().trim().isEmpty()) {
                    continue;
                }

                @SuppressWarnings("unchecked")
                Map<String, Object> basicInfo = objectMapper.readValue(q.getBasicInfo(), Map.class);
                String gender = (String) basicInfo.get("gender");

                @SuppressWarnings("unchecked")
                Map<String, Object> labTests = objectMapper.readValue(q.getLabTests(), Map.class);
                Object valueObj = labTests.get("hdlc");

                if (valueObj != null) {
                    double value;
                    if (valueObj instanceof Number) {
                        value = ((Number) valueObj).doubleValue();
                    } else if (valueObj instanceof String) {
                        value = Double.parseDouble((String) valueObj);
                    } else {
                        continue;
                    }

                    double threshold = "男".equals(gender) ? 1.0 : 1.3;
                    if (value >= threshold) {
                        normalCount++;
                    }
                }
            } catch (Exception e) {
                // 忽略
            }
        }

        int normalPercent = (int) Math.round((normalCount * 100.0) / allValues.size());
        int abnormalPercent = 100 - normalPercent;

        Map<String, Integer> distribution = new HashMap<>();
        distribution.put("normal", normalPercent);
        distribution.put("abnormal", abnormalPercent);
        stats.put("distribution", distribution);

        // 计算风险分布
        int lowRiskCount = 0;
        int mediumRiskCount = 0;
        for (Questionnaire q : questionnaires) {
            try {
                if (q.getLabTests() == null || q.getLabTests().trim().isEmpty()) {
                    continue;
                }

                @SuppressWarnings("unchecked")
                Map<String, Object> basicInfo = objectMapper.readValue(q.getBasicInfo(), Map.class);
                String gender = (String) basicInfo.get("gender");

                @SuppressWarnings("unchecked")
                Map<String, Object> labTests = objectMapper.readValue(q.getLabTests(), Map.class);
                Object valueObj = labTests.get("hdlc");

                if (valueObj != null) {
                    double value;
                    if (valueObj instanceof Number) {
                        value = ((Number) valueObj).doubleValue();
                    } else if (valueObj instanceof String) {
                        value = Double.parseDouble((String) valueObj);
                    } else {
                        continue;
                    }

                    double lowThreshold = "男".equals(gender) ? 1.0 : 1.3;
                    double mediumThreshold = "男".equals(gender) ? 0.9 : 1.1;

                    if (value >= lowThreshold) {
                        lowRiskCount++;
                    } else if (value >= mediumThreshold) {
                        mediumRiskCount++;
                    }
                }
            } catch (Exception e) {
                // 忽略
            }
        }

        int highRiskCount = allValues.size() - lowRiskCount - mediumRiskCount;

        int lowPercent = (int) Math.round((lowRiskCount * 100.0) / allValues.size());
        int mediumPercent = (int) Math.round((mediumRiskCount * 100.0) / allValues.size());
        int highPercent = 100 - lowPercent - mediumPercent;

        Map<String, Integer> riskDistribution = new HashMap<>();
        riskDistribution.put("low", lowPercent);
        riskDistribution.put("medium", mediumPercent);
        riskDistribution.put("high", highPercent);
        stats.put("riskDistribution", riskDistribution);

        return stats;
    }

    /**
     * 计算冠状动脉病变统计
     */
    private Map<String, Object> calculateCoronaryLesionStatistics(List<Questionnaire> questionnaires) {
        Map<String, Object> stats = new HashMap<>();

        List<Questionnaire> validQuestionnaires = questionnaires.stream()
                .filter(q -> q.getCoronaryLesion() != null && !q.getCoronaryLesion().trim().isEmpty())
                .collect(Collectors.toList());

        stats.put("total", validQuestionnaires.size());

        // 统计病变支数分布
        Map<String, Integer> diseasedBranches = new HashMap<>();
        diseasedBranches.put("0", 0);
        diseasedBranches.put("1", 0);
        diseasedBranches.put("2", 0);
        diseasedBranches.put("3", 0);

        // 统计 SYNTAX 评分
        List<Double> syntaxScores = new ArrayList<>();

        for (Questionnaire q : validQuestionnaires) {
            try {
                @SuppressWarnings("unchecked")
                Map<String, Object> coronaryLesion = objectMapper.readValue(q.getCoronaryLesion(), Map.class);

                // 统计病变支数
                Object branchesObj = coronaryLesion.get("diseasedBranches");
                if (branchesObj != null) {
                    int branches;
                    if (branchesObj instanceof Number) {
                        branches = ((Number) branchesObj).intValue();
                    } else if (branchesObj instanceof String) {
                        branches = Integer.parseInt((String) branchesObj);
                    } else {
                        continue;
                    }

                    if (branches >= 0 && branches <= 3) {
                        String key = String.valueOf(branches);
                        diseasedBranches.put(key, diseasedBranches.get(key) + 1);
                    }
                }

                // 统计 SYNTAX 评分
                Object syntaxObj = coronaryLesion.get("syntaxScore");
                if (syntaxObj != null) {
                    double syntax;
                    if (syntaxObj instanceof Number) {
                        syntax = ((Number) syntaxObj).doubleValue();
                    } else if (syntaxObj instanceof String) {
                        syntax = Double.parseDouble((String) syntaxObj);
                    } else {
                        continue;
                    }

                    if (syntax >= 0 && syntax <= 100) {
                        syntaxScores.add(syntax);
                    }
                }
            } catch (Exception e) {
                log.debug("解析冠状动脉病变数据失败，问卷ID: {}", q.getId(), e);
            }
        }

        stats.put("diseasedBranches", diseasedBranches);

        // SYNTAX 评分统计
        Map<String, Object> syntaxScoreStats = new HashMap<>();
        if (syntaxScores.isEmpty()) {
            syntaxScoreStats.put("average", 0.0);
            syntaxScoreStats.put("min", 0);
            syntaxScoreStats.put("max", 0);
        } else {
            double average = syntaxScores.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            double min = syntaxScores.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
            double max = syntaxScores.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);

            syntaxScoreStats.put("average", Math.round(average * 10.0) / 10.0);
            syntaxScoreStats.put("min", (int) min);
            syntaxScoreStats.put("max", (int) max);
        }
        stats.put("syntaxScore", syntaxScoreStats);

        return stats;
    }
}
