package com.coronary.heartdisease.service;

import com.coronary.heartdisease.entity.HealthData;
import com.coronary.heartdisease.entity.HealthReminder;
import com.coronary.heartdisease.repository.HealthDataRepository;
import com.coronary.heartdisease.repository.HealthReminderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 健康助手服务
 * 
 * @author System
 * @version 1.0.0
 */
@Slf4j
@Service
@Transactional
public class HealthService {

    @Autowired
    private HealthReminderRepository healthReminderRepository;

    @Autowired
    private HealthDataRepository healthDataRepository;

    /**
     * 获取健康提醒
     */
    public Map<String, Object> getHealthReminders(String userId, LocalDate date) {
        try {
            if (date == null) {
                date = LocalDate.now();
            }

            List<HealthReminder> reminders = healthReminderRepository.findByUserIdAndDateOrderByScheduledTimeAsc(userId, date);
            
            // 如果没有提醒，生成默认提醒
            if (reminders.isEmpty()) {
                log.info("用户 {} 在日期 {} 没有提醒，生成默认提醒", userId, date);
                reminders = generateDefaultReminders(userId, date);
            }

            List<Map<String, Object>> reminderList = new ArrayList<>();
            for (HealthReminder reminder : reminders) {
                Map<String, Object> reminderMap = Map.of(
                    "id", reminder.getId(),
                    "type", reminder.getType(),
                    "title", reminder.getTitle(),
                    "description", reminder.getDescription() != null ? reminder.getDescription() : "",
                    "icon", reminder.getIcon() != null ? reminder.getIcon() : "💡",
                    "completed", reminder.getCompleted() != null ? reminder.getCompleted() : false,
                    "scheduledTime", reminder.getScheduledTime() != null ? reminder.getScheduledTime().toString() : "09:00",
                    "priority", reminder.getPriority() != null ? reminder.getPriority().toString() : "中"
                );
                reminderList.add(reminderMap);
            }

            log.info("用户 {} 在日期 {} 获取到 {} 个提醒", userId, date, reminderList.size());
            return Map.of(
                "date", date.toString(),
                "reminders", reminderList
            );
        } catch (Exception e) {
            log.error("获取健康提醒失败", e);
            throw new RuntimeException("获取健康提醒失败: " + e.getMessage());
        }
    }

    /**
     * 更新提醒状态
     */
    public void updateReminderStatus(String reminderId, boolean completed) {
        try {
            HealthReminder reminder = healthReminderRepository.findById(reminderId)
                    .orElseThrow(() -> new RuntimeException("提醒不存在"));
            
            reminder.setCompleted(completed);
            healthReminderRepository.save(reminder);
            
            log.info("提醒状态更新成功: {}", reminderId);
        } catch (Exception e) {
            log.error("更新提醒状态失败", e);
            throw new RuntimeException("更新提醒状态失败: " + e.getMessage());
        }
    }

    /**
     * 更新提醒状态（通过用户ID和提醒ID）
     */
    public void updateReminderStatus(String userId, String reminderId, boolean completed) {
        try {
            HealthReminder reminder = healthReminderRepository.findById(reminderId)
                    .orElseThrow(() -> new RuntimeException("提醒不存在"));
            
            // 验证提醒是否属于该用户
            if (!reminder.getUserId().equals(userId)) {
                throw new RuntimeException("无权限更新此提醒");
            }
            
            reminder.setCompleted(completed);
            healthReminderRepository.save(reminder);
            
            log.info("提醒状态更新成功: userId={}, reminderId={}, completed={}", userId, reminderId, completed);
        } catch (Exception e) {
            log.error("更新提醒状态失败: userId={}, reminderId={}, error={}", userId, reminderId, e.getMessage());
            
            // 如果提醒不存在，尝试重新生成当天的提醒
            if (e.getMessage().contains("提醒不存在")) {
                log.info("尝试为用户 {} 重新生成当天的提醒", userId);
                try {
                    generateDefaultReminders(userId, LocalDate.now());
                    // 再次尝试更新
                    HealthReminder newReminder = healthReminderRepository.findById(reminderId)
                            .orElseThrow(() -> new RuntimeException("重新生成提醒后仍无法找到提醒"));
                    
                    if (!newReminder.getUserId().equals(userId)) {
                        throw new RuntimeException("无权限更新此提醒");
                    }
                    
                    newReminder.setCompleted(completed);
                    healthReminderRepository.save(newReminder);
                    
                    log.info("重新生成提醒后更新成功: userId={}, reminderId={}, completed={}", userId, reminderId, completed);
                    return;
                } catch (Exception retryException) {
                    log.error("重新生成提醒后仍更新失败", retryException);
                }
            }
            
            throw new RuntimeException("更新提醒状态失败: " + e.getMessage());
        }
    }

    /**
     * 获取生活习惯建议
     */
    public Map<String, Object> getHealthHabits() {
        try {
            List<Map<String, Object>> habits = new ArrayList<>();
            
            // 饮水建议
            Map<String, Object> waterHabit = Map.of(
                "id", "water_001",
                "category", "饮水",
                "title", "充足饮水",
                "description", "每天至少喝 8 杯水，保持身体水分平衡",
                "icon", "💧",
                "tips", List.of("起床后喝一杯温水", "餐前 30 分钟喝水", "运动后及时补充水分", "睡前 2 小时减少饮水"),
                "difficulty", "低",
                "benefits", List.of("促进新陈代谢", "维持身体机能", "改善皮肤状态")
            );
            habits.add(waterHabit);

            // 运动建议
            Map<String, Object> exerciseHabit = Map.of(
                "id", "exercise_001",
                "category", "运动",
                "title", "规律运动",
                "description", "每周至少进行 150 分钟中等强度运动",
                "icon", "🏃",
                "tips", List.of("选择喜欢的运动方式", "循序渐进增加强度", "运动前充分热身", "运动后适当拉伸"),
                "difficulty", "中",
                "benefits", List.of("增强心肺功能", "控制体重", "改善心情", "提高免疫力")
            );
            habits.add(exerciseHabit);

            // 睡眠建议
            Map<String, Object> sleepHabit = Map.of(
                "id", "sleep_001",
                "category", "睡眠",
                "title", "充足睡眠",
                "description", "每天保证 7-9 小时优质睡眠",
                "icon", "😴",
                "tips", List.of("固定作息时间", "睡前避免电子设备", "保持卧室安静黑暗", "睡前放松身心"),
                "difficulty", "中",
                "benefits", List.of("恢复身体机能", "提高免疫力", "改善记忆", "调节情绪")
            );
            habits.add(sleepHabit);

            return Map.of("habits", habits);
        } catch (Exception e) {
            log.error("获取生活习惯建议失败", e);
            throw new RuntimeException("获取生活习惯建议失败: " + e.getMessage());
        }
    }

    /**
     * 获取健康知识
     */
    public Map<String, Object> getHealthKnowledge(String category, int page, int limit) {
        try {
            // TODO: 实现从数据库获取健康知识
            List<Map<String, Object>> knowledgeList = new ArrayList<>();
            
            Map<String, Object> knowledge = Map.of(
                "id", "knowledge_001",
                "title", "心血管健康基础知识",
                "description", "了解心脏保护的基本知识",
                "icon", "❤️",
                "category", "心血管",
                "content", "心血管疾病是全球主要的死亡原因之一...",
                "tags", List.of("心脏", "血管", "预防"),
                "readTime", "5分钟",
                "difficulty", "初级"
            );
            knowledgeList.add(knowledge);

            return Map.of(
                "total", 1,
                "page", page,
                "limit", limit,
                "list", knowledgeList
            );
        } catch (Exception e) {
            log.error("获取健康知识失败", e);
            throw new RuntimeException("获取健康知识失败: " + e.getMessage());
        }
    }

    /**
     * 生成默认提醒
     */
    private List<HealthReminder> generateDefaultReminders(String userId, LocalDate date) {
        List<HealthReminder> reminders = new ArrayList<>();

        // 先检查是否已经存在当天的提醒
        List<HealthReminder> existingReminders = healthReminderRepository.findByUserIdAndDateOrderByScheduledTimeAsc(userId, date);
        if (!existingReminders.isEmpty()) {
            log.info("用户 {} 在日期 {} 已存在 {} 个提醒", userId, date, existingReminders.size());
            return existingReminders;
        }

        // 生成基于日期的稳定ID，确保同一天生成的提醒ID一致
        String dateStr = date.toString().replace("-", "");
        
        // 检查是否已经存在相同ID的提醒（避免并发问题）
        String waterId = userId + "_water_" + dateStr;
        String exerciseId = userId + "_exercise_" + dateStr;
        
        if (healthReminderRepository.existsById(waterId) || healthReminderRepository.existsById(exerciseId)) {
            log.info("提醒ID已存在，重新查询数据库");
            return healthReminderRepository.findByUserIdAndDateOrderByScheduledTimeAsc(userId, date);
        }
        
        // 喝水提醒
        HealthReminder waterReminder = new HealthReminder();
        waterReminder.setId(waterId);
        waterReminder.setUserId(userId);
        waterReminder.setType("water");
        waterReminder.setTitle("喝水提醒");
        waterReminder.setDescription("今天已喝 6 杯水，还需 2 杯");
        waterReminder.setIcon("💧");
        waterReminder.setScheduledTime(LocalTime.of(9, 0));
        waterReminder.setPriority(HealthReminder.Priority.中);
        waterReminder.setCompleted(false);
        waterReminder.setDate(date);
        reminders.add(waterReminder);

        // 运动提醒
        HealthReminder exerciseReminder = new HealthReminder();
        exerciseReminder.setId(exerciseId);
        exerciseReminder.setUserId(userId);
        exerciseReminder.setType("exercise");
        exerciseReminder.setTitle("运动提醒");
        exerciseReminder.setDescription("建议进行 30 分钟有氧运动");
        exerciseReminder.setIcon("🚶");
        exerciseReminder.setScheduledTime(LocalTime.of(18, 0));
        exerciseReminder.setPriority(HealthReminder.Priority.高);
        exerciseReminder.setCompleted(false);
        exerciseReminder.setDate(date);
        reminders.add(exerciseReminder);

        // 保存到数据库
        try {
            healthReminderRepository.saveAll(reminders);
            log.info("为用户 {} 在日期 {} 生成了 {} 个默认提醒", userId, date, reminders.size());
        } catch (Exception e) {
            log.error("保存默认提醒失败", e);
            // 如果保存失败，可能是并发问题，重新查询数据库
            return healthReminderRepository.findByUserIdAndDateOrderByScheduledTimeAsc(userId, date);
        }
        
        return reminders;
    }

    /**
     * 获取健康数据历史
     */
    public Map<String, Object> getHealthDataHistory(String userId, String type, int page, int limit) {
        try {
            Pageable pageable = PageRequest.of(page - 1, limit);
            Page<HealthData> dataPage;
            
            if (type != null && !type.trim().isEmpty()) {
                // 按类型查询
                dataPage = healthDataRepository.findByUserIdAndTypeOrderByRecordedAtDesc(userId, type, pageable);
            } else {
                // 查询所有类型
                dataPage = healthDataRepository.findByUserIdOrderByRecordedAtDesc(userId, pageable);
            }

            List<Map<String, Object>> dataList = new ArrayList<>();
            for (HealthData data : dataPage.getContent()) {
                Map<String, Object> dataMap = new HashMap<>();
                dataMap.put("id", data.getId());
                dataMap.put("type", data.getType());
                dataMap.put("value", data.getValue());
                dataMap.put("unit", data.getUnit() != null ? data.getUnit() : "");
                dataMap.put("recordedAt", data.getRecordedAt() != null ? 
                    data.getRecordedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");
                dataMap.put("notes", data.getNotes() != null ? data.getNotes() : "");
                dataList.add(dataMap);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("list", dataList);
            result.put("total", dataPage.getTotalElements());
            result.put("page", page);
            result.put("limit", limit);
            result.put("totalPages", dataPage.getTotalPages());

            log.info("用户 {} 获取健康数据历史，类型: {}, 总数: {}", userId, type, dataPage.getTotalElements());
            return result;
        } catch (Exception e) {
            log.error("获取健康数据历史失败", e);
            throw new RuntimeException("获取健康数据历史失败: " + e.getMessage());
        }
    }

    /**
     * 添加健康数据
     */
    public Map<String, Object> addHealthData(String userId, Object request) {
        try {
            // 解析请求对象
            Map<String, Object> requestMap;
            if (request instanceof Map) {
                requestMap = (Map<String, Object>) request;
            } else {
                // 如果是 DTO 对象，转换为 Map
                requestMap = new HashMap<>();
                try {
                    java.lang.reflect.Method getType = request.getClass().getMethod("getType");
                    java.lang.reflect.Method getValue = request.getClass().getMethod("getValue");
                    java.lang.reflect.Method getUnit = request.getClass().getMethod("getUnit");
                    java.lang.reflect.Method getRecordedAt = request.getClass().getMethod("getRecordedAt");
                    java.lang.reflect.Method getNotes = request.getClass().getMethod("getNotes");
                    
                    requestMap.put("type", getType.invoke(request));
                    requestMap.put("value", getValue.invoke(request));
                    requestMap.put("unit", getUnit.invoke(request));
                    requestMap.put("recordedAt", getRecordedAt.invoke(request));
                    requestMap.put("notes", getNotes.invoke(request));
                } catch (Exception e) {
                    log.error("解析请求对象失败", e);
                    throw new RuntimeException("请求参数格式错误");
                }
            }

            String type = (String) requestMap.get("type");
            String value = (String) requestMap.get("value");
            String unit = (String) requestMap.get("unit");
            String recordedAtStr = (String) requestMap.get("recordedAt");
            String notes = (String) requestMap.get("notes");

            if (type == null || type.trim().isEmpty()) {
                throw new RuntimeException("数据类型不能为空");
            }
            if (value == null || value.trim().isEmpty()) {
                throw new RuntimeException("数据值不能为空");
            }

            HealthData healthData = new HealthData();
            healthData.setId(UUID.randomUUID().toString().replace("-", ""));
            healthData.setUserId(userId);
            healthData.setType(type);
            healthData.setValue(value);
            healthData.setUnit(unit);

            // 解析记录时间
            if (recordedAtStr != null && !recordedAtStr.trim().isEmpty()) {
                try {
                    LocalDateTime recordedAt = LocalDateTime.parse(recordedAtStr, 
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                    healthData.setRecordedAt(recordedAt);
                } catch (Exception e) {
                    // 尝试其他格式
                    try {
                        LocalDateTime recordedAt = LocalDateTime.parse(recordedAtStr, 
                            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"));
                        healthData.setRecordedAt(recordedAt);
                    } catch (Exception e2) {
                        log.warn("解析记录时间失败，使用当前时间: {}", recordedAtStr);
                        healthData.setRecordedAt(LocalDateTime.now());
                    }
                }
            } else {
                healthData.setRecordedAt(LocalDateTime.now());
            }

            healthData.setNotes(notes);

            healthData = healthDataRepository.save(healthData);

            Map<String, Object> result = new HashMap<>();
            result.put("id", healthData.getId());
            result.put("type", healthData.getType());
            result.put("value", healthData.getValue());
            result.put("unit", healthData.getUnit());
            result.put("recordedAt", healthData.getRecordedAt() != null ? 
                healthData.getRecordedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : "");

            log.info("健康数据添加成功: userId={}, type={}, value={}", userId, type, value);
            return result;
        } catch (Exception e) {
            log.error("添加健康数据失败", e);
            throw new RuntimeException("添加健康数据失败: " + e.getMessage());
        }
    }
}
