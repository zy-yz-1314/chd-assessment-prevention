package com.coronary.heartdisease.service;

import com.coronary.heartdisease.dto.UserProfileRequest;
import com.coronary.heartdisease.dto.UserProfileResponse;
import com.coronary.heartdisease.entity.User;
import com.coronary.heartdisease.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户服务
 * 
 * @author System
 * @version 1.0.0
 */
@Slf4j
@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 获取用户资料
     */
    public UserProfileResponse getUserProfile(String userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            UserProfileResponse response = new UserProfileResponse();
            response.setUserId(user.getId());
            response.setUsername(user.getUsername());
            response.setEmail(user.getEmail());
            response.setPhone(user.getPhone());
            response.setNickname(user.getNickname());
            response.setAvatar(user.getAvatar());
            response.setGender(user.getGender() != null ? user.getGender().toString() : null);
            response.setBirth(user.getBirth());
            response.setRegion(user.getRegion());
            response.setAddress(user.getAddress());
            response.setCreatedAt(user.getCreatedAt());
            response.setUpdatedAt(user.getUpdatedAt());

            // 解析偏好设置
            if (user.getPreferences() != null) {
                UserProfileResponse.Preferences preferences = objectMapper.readValue(
                    user.getPreferences(), UserProfileResponse.Preferences.class);
                response.setPreferences(preferences);
            }

            return response;
        } catch (Exception e) {
            log.error("获取用户资料失败", e);
            throw new RuntimeException("获取用户资料失败: " + e.getMessage());
        }
    }

    /**
     * 更新用户资料
     */
    public UserProfileResponse updateUserProfile(String userId, UserProfileRequest request) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            // 更新基本信息
            if (request.getNickname() != null) {
                user.setNickname(request.getNickname());
            }
            if (request.getPhone() != null) {
                user.setPhone(request.getPhone());
            }
            if (request.getEmail() != null) {
                // 检查邮箱是否已被其他用户使用
                if (!user.getEmail().equals(request.getEmail()) && 
                    userRepository.existsByEmail(request.getEmail())) {
                    throw new RuntimeException("邮箱已被其他用户使用");
                }
                user.setEmail(request.getEmail());
            }
            if (request.getGender() != null) {
                user.setGender(User.Gender.valueOf(request.getGender()));
            }
            if (request.getBirth() != null) {
                user.setBirth(request.getBirth());
            }
            if (request.getRegion() != null) {
                user.setRegion(request.getRegion());
            }
            if (request.getAddress() != null) {
                user.setAddress(request.getAddress());
            }

            // 更新偏好设置
            if (request.getPreferences() != null) {
                user.setPreferences(objectMapper.writeValueAsString(request.getPreferences()));
            }

            user.setUpdatedAt(LocalDateTime.now());
            user = userRepository.save(user);

            // 构建响应
            UserProfileResponse response = new UserProfileResponse();
            response.setUserId(user.getId());
            response.setUsername(user.getUsername());
            response.setEmail(user.getEmail());
            response.setPhone(user.getPhone());
            response.setNickname(user.getNickname());
            response.setAvatar(user.getAvatar());
            response.setGender(user.getGender() != null ? user.getGender().toString() : null);
            response.setBirth(user.getBirth());
            response.setRegion(user.getRegion());
            response.setAddress(user.getAddress());
            response.setCreatedAt(user.getCreatedAt());
            response.setUpdatedAt(user.getUpdatedAt());

            // 解析偏好设置
            if (user.getPreferences() != null) {
                UserProfileResponse.Preferences preferences = objectMapper.readValue(
                    user.getPreferences(), UserProfileResponse.Preferences.class);
                response.setPreferences(preferences);
            }

            log.info("用户资料更新成功: {}", userId);
            return response;
        } catch (Exception e) {
            log.error("更新用户资料失败", e);
            throw new RuntimeException("更新用户资料失败: " + e.getMessage());
        }
    }

    /**
     * 上传头像
     */
    public String uploadAvatar(String userId, String avatarUrl) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            user.setAvatar(avatarUrl);
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);

            log.info("头像上传成功: {}", userId);
            return avatarUrl;
        } catch (Exception e) {
            log.error("头像上传失败", e);
            throw new RuntimeException("头像上传失败: " + e.getMessage());
        }
    }

    /**
     * 修改密码
     */
    public void changePassword(String userId, String oldPassword, String newPassword) {
        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            // 验证旧密码
            if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
                throw new RuntimeException("原密码错误");
            }

            // 更新密码
            user.setPasswordHash(passwordEncoder.encode(newPassword));
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);

            log.info("密码修改成功: {}", userId);
        } catch (Exception e) {
            log.error("密码修改失败", e);
            throw new RuntimeException("密码修改失败: " + e.getMessage());
        }
    }
}
