package com.coronary.heartdisease.controller;

import com.coronary.heartdisease.common.Result;
import com.coronary.heartdisease.service.AnalysisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 风险评估分析控制器
 * 
 * @author System
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/analysis")
public class AnalysisController {

    @Autowired
    private AnalysisService analysisService;

    /**
     * 获取风险分析报告
     */
    @GetMapping("/report/{questionnaireId}")
    public Result<Map<String, Object>> getRiskReport(
            @PathVariable String questionnaireId,
            HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID（用于权限验证）
            String userId = httpRequest.getHeader("X-User-Id");
            
            // 参数验证
            if (questionnaireId == null || questionnaireId.trim().isEmpty()) {
                log.error("获取风险分析报告失败：问卷ID为空");
                return Result.badRequest("问卷ID不能为空");
            }
            
            log.info("获取风险分析报告请求，问卷ID: {}, 用户ID: {}", questionnaireId, userId);

            Map<String, Object> report = analysisService.getRiskReport(questionnaireId, userId);
            return Result.success("获取风险分析报告成功", report);
        } catch (RuntimeException e) {
            log.error("获取风险分析报告失败: {}", e.getMessage());
            // 根据错误消息返回不同的状态码
            if (e.getMessage().contains("问卷不存在")) {
                return Result.notFound(e.getMessage());
            } else if (e.getMessage().contains("无权访问")) {
                return Result.forbidden(e.getMessage());
            } else if (e.getMessage().contains("不能为空")) {
                return Result.badRequest(e.getMessage());
            }
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("获取风险分析报告失败，问卷ID: {}", questionnaireId, e);
            return Result.error("获取风险分析报告失败: " + e.getMessage());
        }
    }

    /**
     * 获取个性化建议
     */
    @GetMapping("/recommendations/{questionnaireId}")
    public Result<Map<String, Object>> getPersonalizedRecommendations(
            @PathVariable String questionnaireId,
            HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID（可选，用于验证权限）
            String userId = httpRequest.getHeader("X-User-Id");
            log.debug("获取个性化建议，问卷ID: {}, 用户ID: {}", questionnaireId, userId);

            Map<String, Object> recommendations = analysisService.getPersonalizedRecommendations(questionnaireId);
            return Result.success("获取个性化建议成功", recommendations);
        } catch (RuntimeException e) {
            log.error("获取个性化建议失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("获取个性化建议失败", e);
            return Result.error("获取个性化建议失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户历史风险评估报告列表
     */
    @GetMapping("/reports/history")
    public Result<Map<String, Object>> getHistoryReports(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "desc") String sort,
            HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID
            String userId = httpRequest.getHeader("X-User-Id");
            if (userId == null || userId.trim().isEmpty()) {
                return Result.badRequest("用户ID不能为空");
            }

            log.debug("获取历史报告列表，用户ID: {}, 页码: {}, 每页: {}, 排序: {}", userId, page, limit, sort);

            Map<String, Object> reports = analysisService.getHistoryReports(userId, page, limit, sort);
            return Result.success("获取历史报告列表成功", reports);
        } catch (RuntimeException e) {
            log.error("获取历史报告列表失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("获取历史报告列表失败", e);
            return Result.error("获取历史报告列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取报告统计信息
     */
    @GetMapping("/reports/statistics")
    public Result<Map<String, Object>> getReportStatistics(
            HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID
            String userId = httpRequest.getHeader("X-User-Id");
            if (userId == null || userId.trim().isEmpty()) {
                return Result.badRequest("用户ID不能为空");
            }

            log.debug("获取报告统计信息，用户ID: {}", userId);

            Map<String, Object> statistics = analysisService.getReportStatistics(userId);
            return Result.success("获取报告统计信息成功", statistics);
        } catch (RuntimeException e) {
            log.error("获取报告统计信息失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("获取报告统计信息失败", e);
            return Result.error("获取报告统计信息失败: " + e.getMessage());
        }
    }

    /**
     * 获取历史总体数据分析统计
     */
    @GetMapping("/data/statistics")
    public Result<Map<String, Object>> getDataStatistics(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String ageRange,
            HttpServletRequest httpRequest) {
        try {
            // 参数验证
            if (startDate != null && !startDate.trim().isEmpty()) {
                try {
                    java.time.LocalDate.parse(startDate);
                } catch (Exception e) {
                    return Result.badRequest("开始日期格式错误，应为 YYYY-MM-DD 格式");
                }
            }
            
            if (endDate != null && !endDate.trim().isEmpty()) {
                try {
                    java.time.LocalDate.parse(endDate);
                } catch (Exception e) {
                    return Result.badRequest("结束日期格式错误，应为 YYYY-MM-DD 格式");
                }
            }
            
            // 验证日期范围
            if (startDate != null && !startDate.trim().isEmpty() && 
                endDate != null && !endDate.trim().isEmpty()) {
                java.time.LocalDate start = java.time.LocalDate.parse(startDate);
                java.time.LocalDate end = java.time.LocalDate.parse(endDate);
                if (start.isAfter(end)) {
                    return Result.badRequest("开始日期不能晚于结束日期");
                }
            }
            
            // 验证性别参数
            if (gender != null && !gender.trim().isEmpty()) {
                if (!"男".equals(gender) && !"女".equals(gender)) {
                    return Result.badRequest("性别参数只能是'男'或'女'");
                }
            }
            
            // 验证年龄范围格式
            if (ageRange != null && !ageRange.trim().isEmpty()) {
                String[] range = ageRange.split("-");
                if (range.length != 2) {
                    return Result.badRequest("年龄范围格式错误，应为 '20-30' 格式");
                }
                try {
                    int minAge = Integer.parseInt(range[0].trim());
                    int maxAge = Integer.parseInt(range[1].trim());
                    if (minAge < 0 || maxAge < 0 || minAge > maxAge) {
                        return Result.badRequest("年龄范围无效");
                    }
                } catch (NumberFormatException e) {
                    return Result.badRequest("年龄范围格式错误，应为数字范围");
                }
            }

            log.debug("获取数据分析统计，开始日期: {}, 结束日期: {}, 性别: {}, 年龄范围: {}", 
                    startDate, endDate, gender, ageRange);

            Map<String, Object> statistics = analysisService.getDataStatistics(startDate, endDate, gender, ageRange);
            return Result.success("获取数据分析成功", statistics);
        } catch (RuntimeException e) {
            log.error("获取数据分析统计失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("获取数据分析统计失败", e);
            return Result.error("获取数据分析统计失败: " + e.getMessage());
        }
    }
}
