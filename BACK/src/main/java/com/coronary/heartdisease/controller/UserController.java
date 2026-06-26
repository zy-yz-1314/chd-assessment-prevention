package com.coronary.heartdisease.controller;

import com.coronary.heartdisease.common.Result;
import com.coronary.heartdisease.dto.UserProfileRequest;
import com.coronary.heartdisease.dto.UserProfileResponse;
import com.coronary.heartdisease.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Map;

/**
 * 用户控制器
 * 
 * @author System
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/user")
@Validated
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 获取用户资料
     */
    @GetMapping("/profile")
    public Result<UserProfileResponse> getUserProfile(HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID
            String userId = httpRequest.getHeader("X-User-Id");
            if (userId == null || userId.trim().isEmpty()) {
                return Result.badRequest("用户ID不能为空");
            }

            UserProfileResponse response = userService.getUserProfile(userId);
            return Result.success(response);
        } catch (Exception e) {
            log.error("获取用户资料失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新用户资料
     */
    @PutMapping("/profile")
    public Result<UserProfileResponse> updateUserProfile(
            @Valid @RequestBody UserProfileRequest request,
            HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID
            String userId = httpRequest.getHeader("X-User-Id");
            if (userId == null || userId.trim().isEmpty()) {
                return Result.badRequest("用户ID不能为空");
            }

            UserProfileResponse response = userService.updateUserProfile(userId, request);
            return Result.success("用户资料更新成功", response);
        } catch (Exception e) {
            log.error("更新用户资料失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 上传头像
     */
    @PostMapping("/avatar")
    public Result<Map<String, String>> uploadAvatar(
            @RequestParam("avatar") MultipartFile file,
            HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID
            String userId = httpRequest.getHeader("X-User-Id");
            if (userId == null || userId.trim().isEmpty()) {
                return Result.badRequest("用户ID不能为空");
            }

            // TODO: 实现文件上传逻辑
            String avatarUrl = "https://example.com/avatars/" + userId + ".jpg";
            userService.uploadAvatar(userId, avatarUrl);

            return Result.success(Map.of("avatarUrl", avatarUrl));
        } catch (Exception e) {
            log.error("头像上传失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<String> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            HttpServletRequest httpRequest) {
        try {
            // 从请求头获取用户ID
            String userId = httpRequest.getHeader("X-User-Id");
            if (userId == null || userId.trim().isEmpty()) {
                return Result.badRequest("用户ID不能为空");
            }

            userService.changePassword(userId, request.getOldPassword(), request.getNewPassword());
            return Result.success("密码修改成功");
        } catch (Exception e) {
            log.error("密码修改失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 修改密码请求DTO
     */
    public static class ChangePasswordRequest {
        private String oldPassword;
        private String newPassword;

        public String getOldPassword() {
            return oldPassword;
        }

        public void setOldPassword(String oldPassword) {
            this.oldPassword = oldPassword;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }
}
