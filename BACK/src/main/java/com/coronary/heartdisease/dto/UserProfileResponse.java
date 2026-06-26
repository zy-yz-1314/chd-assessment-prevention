package com.coronary.heartdisease.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户资料响应DTO
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class UserProfileResponse {

    private String userId;
    private String username;
    private String email;
    private String phone;
    private String nickname;
    private String avatar;
    private String gender;
    private LocalDate birth;
    private String region;
    private String address;
    private Preferences preferences;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * 用户偏好设置
     */
    @Data
    public static class Preferences {
        private Boolean msgNotification;
        private Boolean emailSubscription;
        private Boolean darkMode;
    }
}
