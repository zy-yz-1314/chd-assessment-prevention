package com.coronary.heartdisease.service;

import com.coronary.heartdisease.entity.SystemConfig;
import com.coronary.heartdisease.repository.SystemConfigRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 系统配置服务
 * 
 * @author System
 * @version 1.0.0
 */
@Slf4j
@Service
public class SystemConfigService {

    @Autowired
    private SystemConfigRepository systemConfigRepository;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 获取系统配置
     */
    public Map<String, Object> getSystemConfig() {
        try {
            SystemConfig appConfig = systemConfigRepository.findByConfigKey("app_config")
                    .orElse(null);

            if (appConfig != null) {
                @SuppressWarnings("unchecked")
                Map<String, Object> config = objectMapper.readValue(appConfig.getConfigValue(), Map.class);
                return config;
            } else {
                // 如果数据库中没有配置，返回默认配置
                log.warn("系统配置不存在，返回默认配置");
                return getDefaultSystemConfig();
            }
        } catch (Exception e) {
            log.error("获取系统配置失败，返回默认配置", e);
            return getDefaultSystemConfig();
        }
    }

    /**
     * 获取默认系统配置
     */
    private Map<String, Object> getDefaultSystemConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("appVersion", "1.0.0");
        config.put("minVersion", "1.0.0");
        config.put("updateRequired", false);
        
        Map<String, Object> features = new HashMap<>();
        features.put("questionnaire", true);
        features.put("analysis", true);
        features.put("healthAssistant", true);
        config.put("features", features);
        
        Map<String, Object> questionnaire = new HashMap<>();
        questionnaire.put("maxAge", 85);
        questionnaire.put("minAge", 20);
        questionnaire.put("races", new String[]{"汉族", "回族", "藏族", "维吾尔族", "蒙古族", "其他"});
        questionnaire.put("educations", new String[]{"高中及以下", "大专", "本科", "硕士", "博士及以上"});
        questionnaire.put("incomes", new String[]{"< 5k / 月", "5k - 10k / 月", "10k - 20k / 月", "> 20k / 月"});
        config.put("questionnaire", questionnaire);
        
        return config;
    }

    /**
     * 获取问卷选项配置
     */
    public Map<String, Object> getQuestionnaireOptions() {
        try {
            SystemConfig optionsConfig = systemConfigRepository.findByConfigKey("questionnaire_options")
                    .orElseThrow(() -> new RuntimeException("问卷选项配置不存在"));

            @SuppressWarnings("unchecked")
            Map<String, Object> options = objectMapper.readValue(optionsConfig.getConfigValue(), Map.class);
            return options;
        } catch (Exception e) {
            log.error("获取问卷选项配置失败", e);
            throw new RuntimeException("获取问卷选项配置失败: " + e.getMessage());
        }
    }

    /**
     * 获取地区数据
     */
    public Map<String, Object> getRegions() {
        try {
            // TODO: 实现获取地区数据逻辑
            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("data", new Object[0]);
            return result;
        } catch (Exception e) {
            log.error("获取地区数据失败", e);
            throw new RuntimeException("获取地区数据失败: " + e.getMessage());
        }
    }
}
