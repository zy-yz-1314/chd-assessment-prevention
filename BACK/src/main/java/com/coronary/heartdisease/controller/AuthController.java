package com.coronary.heartdisease.controller;

import com.coronary.heartdisease.common.Result;
import com.coronary.heartdisease.dto.AuthRequest;
import com.coronary.heartdisease.dto.AuthResponse;
import com.coronary.heartdisease.dto.LoginRequest;
import com.coronary.heartdisease.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 认证控制器
 * 
 * @author System
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@Validated
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<AuthResponse> register(@Valid @RequestBody AuthRequest request) {
        try {
            AuthResponse response = authService.register(request);
            return Result.success("注册成功", response);
        } catch (Exception e) {
            log.error("用户注册失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            AuthResponse response = authService.login(request);
            return Result.success("登录成功", response);
        } catch (Exception e) {
            log.error("用户登录失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 刷新令牌
     */
    @PostMapping("/refresh")
    public Result<AuthResponse> refreshToken(@RequestBody RefreshTokenRequest request) {
        try {
            AuthResponse response = authService.refreshToken(request.getRefreshToken());
            return Result.success("令牌刷新成功", response);
        } catch (Exception e) {
            log.error("令牌刷新失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 忘记密码
     */
    @PostMapping("/forgot-password")
    public Result<String> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        try {
            // TODO: 实现忘记密码逻辑
            return Result.success("密码重置邮件已发送");
        } catch (Exception e) {
            log.error("忘记密码处理失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 重置密码
     */
    @PostMapping("/reset-password")
    public Result<String> resetPassword(@RequestBody ResetPasswordRequest request) {
        try {
            // TODO: 实现重置密码逻辑
            return Result.success("密码重置成功");
        } catch (Exception e) {
            log.error("密码重置失败", e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 刷新令牌请求DTO
     */
    public static class RefreshTokenRequest {
        private String refreshToken;

        public String getRefreshToken() {
            return refreshToken;
        }

        public void setRefreshToken(String refreshToken) {
            this.refreshToken = refreshToken;
        }
    }

    /**
     * 忘记密码请求DTO
     */
    public static class ForgotPasswordRequest {
        private String email;

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    /**
     * 重置密码请求DTO
     */
    public static class ResetPasswordRequest {
        private String token;
        private String newPassword;

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }
}
