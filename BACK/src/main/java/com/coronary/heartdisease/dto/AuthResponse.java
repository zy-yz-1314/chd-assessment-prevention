package com.coronary.heartdisease.dto;

import lombok.Data;

/**
 * 认证响应DTO
 * 
 * @author System
 * @version 1.0.0
 */
@Data
public class AuthResponse {

    private String userId;
    private String username;
    private String email;
    private String token;
    private Long expiresIn;
    private String refreshToken;
}
