package com.coronary.heartdisease.dto;

import lombok.Data;

import javax.validation.constraints.Email;
import javax.validation.constraints.Pattern;
import java.time.LocalDate;

/**
 * 用户资料更新请求DTO
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class UserProfileRequest {

    private String nickname;
    
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    @Email(message = "邮箱格式不正确")
    private String email;
    
    private String gender;
    private LocalDate birth;
    private String region;
    private String address;
    private Preferences preferences;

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
