package com.coronary.heartdisease.controller;

import com.coronary.heartdisease.common.Result;
import com.coronary.heartdisease.dto.QuestionnaireRequest;
import com.coronary.heartdisease.dto.QuestionnaireResponse;
import com.coronary.heartdisease.service.QuestionnaireService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 问卷控制器
 * 
 * @author System
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/questionnaire")
@Validated
public class QuestionnaireController {

    @Autowired
    private QuestionnaireService questionnaireService;

    /**
     * 提交问卷
     */
    @PostMapping("/submit")
    public Result<QuestionnaireResponse> submitQuestionnaire(
            @Valid @RequestBody QuestionnaireRequest request,
            HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID
            String userId = httpRequest.getHeader("X-User-Id");
            if (userId == null || userId.trim().isEmpty()) {
                return Result.badRequest("用户ID不能为空");
            }

            QuestionnaireResponse response = questionnaireService.submitQuestionnaire(userId, request);
            return Result.success("问卷提交成功", response);
        } catch (Exception e) {
            log.error("问卷提交失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取问卷历史
     */
    @GetMapping("/history")
    public Result<Object> getQuestionnaireHistory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String type,
            HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID
            String userId = httpRequest.getHeader("X-User-Id");
            if (userId == null || userId.trim().isEmpty()) {
                return Result.badRequest("用户ID不能为空");
            }

            // TODO: 实现获取问卷历史逻辑
            return Result.success("获取问卷历史成功");
        } catch (Exception e) {
            log.error("获取问卷历史失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取问卷详情
     */
    @GetMapping("/{questionnaireId}")
    public Result<Object> getQuestionnaireDetail(
            @PathVariable String questionnaireId,
            HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID
            String userId = httpRequest.getHeader("X-User-Id");
            if (userId == null || userId.trim().isEmpty()) {
                return Result.badRequest("用户ID不能为空");
            }

            // TODO: 实现获取问卷详情逻辑
            return Result.success("获取问卷详情成功");
        } catch (Exception e) {
            log.error("获取问卷详情失败", e);
            return Result.error(e.getMessage());
        }
    }
}
