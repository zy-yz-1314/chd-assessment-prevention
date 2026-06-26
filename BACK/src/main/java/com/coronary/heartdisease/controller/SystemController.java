package com.coronary.heartdisease.controller;

import com.coronary.heartdisease.common.Result;
import com.coronary.heartdisease.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 系统配置控制器
 * 
 * @author System
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/system")
public class SystemController {

    @Autowired
    private SystemConfigService systemConfigService;

    /**
     * 获取系统配置
     */
    @GetMapping("/config")
    public Result<Map<String, Object>> getSystemConfig() {
        try {
            Map<String, Object> config = systemConfigService.getSystemConfig();
            return Result.success(config);
        } catch (Exception e) {
            log.error("获取系统配置失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取地区数据
     */
    @GetMapping("/regions")
    public Result<Map<String, Object>> getRegions() {
        try {
            Map<String, Object> regions = systemConfigService.getRegions();
            return Result.success(regions);
        } catch (Exception e) {
            log.error("获取地区数据失败", e);
            return Result.error(e.getMessage());
        }
    }
}
