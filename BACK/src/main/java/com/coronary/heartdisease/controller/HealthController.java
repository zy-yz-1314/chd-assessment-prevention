package com.coronary.heartdisease.controller;

import com.coronary.heartdisease.common.Result;
import com.coronary.heartdisease.service.HealthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.Map;

/**
 * 健康助手控制器
 * 
 * @author System
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/health")
public class HealthController {

    @Autowired
    private HealthService healthService;

    /**
     * 获取健康提醒
     */
    @GetMapping("/reminders")
    public Result<Map<String, Object>> getHealthReminders(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID
            String userId = httpRequest.getHeader("X-User-Id");
            if (userId == null || userId.trim().isEmpty()) {
                return Result.badRequest("用户ID不能为空");
            }

            Map<String, Object> reminders = healthService.getHealthReminders(userId, date);
            return Result.success(reminders);
        } catch (Exception e) {
            log.error("获取健康提醒失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新提醒状态
     */
    @PutMapping("/reminders/{reminderId}")
    public Result<String> updateReminderStatus(
            @PathVariable String reminderId,
            @RequestBody UpdateReminderRequest request,
            HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID
            String userId = httpRequest.getHeader("X-User-Id");
            if (userId == null || userId.trim().isEmpty()) {
                return Result.badRequest("用户ID不能为空");
            }

            healthService.updateReminderStatus(userId, reminderId, request.isCompleted());
            return Result.success("提醒状态更新成功");
        } catch (Exception e) {
            log.error("更新提醒状态失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取生活习惯建议
     */
    @GetMapping("/habits")
    public Result<Map<String, Object>> getHealthHabits(HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID
            String userId = httpRequest.getHeader("X-User-Id");
            if (userId == null || userId.trim().isEmpty()) {
                return Result.badRequest("用户ID不能为空");
            }

            Map<String, Object> habits = healthService.getHealthHabits();
            return Result.success(habits);
        } catch (Exception e) {
            log.error("获取生活习惯建议失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取健康知识
     */
    @GetMapping("/knowledge")
    public Result<Map<String, Object>> getHealthKnowledge(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID
            String userId = httpRequest.getHeader("X-User-Id");
            if (userId == null || userId.trim().isEmpty()) {
                return Result.badRequest("用户ID不能为空");
            }

            Map<String, Object> knowledge = healthService.getHealthKnowledge(category, page, limit);
            return Result.success(knowledge);
        } catch (Exception e) {
            log.error("获取健康知识失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取健康数据历史
     */
    @GetMapping("/data")
    public Result<Map<String, Object>> getHealthDataHistory(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID
            String userId = httpRequest.getHeader("X-User-Id");
            if (userId == null || userId.trim().isEmpty()) {
                return Result.badRequest("用户ID不能为空");
            }

            Map<String, Object> data = healthService.getHealthDataHistory(userId, type, page, limit);
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取健康数据历史失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 添加健康数据
     */
    @PostMapping("/data")
    public Result<Map<String, Object>> addHealthData(
            @RequestBody AddHealthDataRequest request,
            HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID
            String userId = httpRequest.getHeader("X-User-Id");
            if (userId == null || userId.trim().isEmpty()) {
                return Result.badRequest("用户ID不能为空");
            }

            Map<String, Object> data = healthService.addHealthData(userId, request);
            return Result.success("健康数据添加成功", data);
        } catch (Exception e) {
            log.error("添加健康数据失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新提醒状态请求DTO
     */
    public static class UpdateReminderRequest {
        private boolean completed;

        public boolean isCompleted() {
            return completed;
        }

        public void setCompleted(boolean completed) {
            this.completed = completed;
        }
    }

    /**
     * 添加健康数据请求DTO
     */
    public static class AddHealthDataRequest {
        private String type;
        private String value;
        private String unit;
        private String recordedAt;
        private String notes;

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }

        public String getUnit() {
            return unit;
        }

        public void setUnit(String unit) {
            this.unit = unit;
        }

        public String getRecordedAt() {
            return recordedAt;
        }

        public void setRecordedAt(String recordedAt) {
            this.recordedAt = recordedAt;
        }

        public String getNotes() {
            return notes;
        }

        public void setNotes(String notes) {
            this.notes = notes;
        }
    }
}
