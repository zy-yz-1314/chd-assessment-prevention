package com.coronary.heartdisease.service;

import com.coronary.heartdisease.dto.AuthRequest;
import com.coronary.heartdisease.dto.AuthResponse;
import com.coronary.heartdisease.dto.LoginRequest;
import com.coronary.heartdisease.entity.User;
import com.coronary.heartdisease.repository.UserRepository;
import com.coronary.heartdisease.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 认证服务
 * 
 * @author System
 * @version 1.0.0
 */
@Slf4j
@Service
@Transactional
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Value("${jwt.expiration}")
    private Long expiration;

    /**
     * 用户注册
     */
    public AuthResponse register(AuthRequest request) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }

        // 检查邮箱是否已存在
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("邮箱已存在");
        }

        // 验证密码确认
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("两次输入的密码不一致");
        }

        // 创建用户
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        user = userRepository.save(user);

        // 生成令牌
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());

        // 构建响应
        AuthResponse response = new AuthResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setToken(token);
        response.setExpiresIn(expiration / 1000); // 转换为秒
        response.setRefreshToken(refreshToken);

        log.info("用户注册成功: {}", user.getUsername());
        return response;
    }

    /**
     * 用户登录
     */
    public AuthResponse login(LoginRequest request) {
        // 查找用户
        User user = userRepository.findByUsernameOrEmail(request.getAccount())
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("密码错误");
        }

        // 生成令牌
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());

        // 构建响应
        AuthResponse response = new AuthResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setToken(token);
        response.setExpiresIn(expiration / 1000); // 转换为秒
        response.setRefreshToken(refreshToken);

        log.info("用户登录成功: {}", user.getUsername());
        return response;
    }

    /**
     * 刷新令牌
     */
    public AuthResponse refreshToken(String refreshToken) {
        try {
            // 验证刷新令牌
            String userId = jwtUtil.getUserIdFromToken(refreshToken);
            if (jwtUtil.isTokenExpired(refreshToken)) {
                throw new RuntimeException("刷新令牌已过期");
            }

            // 查找用户
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));

            // 生成新的访问令牌
            String newToken = jwtUtil.generateToken(user.getId(), user.getUsername());
            String newRefreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getUsername());

            // 构建响应
            AuthResponse response = new AuthResponse();
            response.setUserId(user.getId());
            response.setUsername(user.getUsername());
            response.setEmail(user.getEmail());
            response.setToken(newToken);
            response.setExpiresIn(expiration / 1000);
            response.setRefreshToken(newRefreshToken);

            log.info("令牌刷新成功: {}", user.getUsername());
            return response;
        } catch (Exception e) {
            log.error("令牌刷新失败", e);
            throw new RuntimeException("令牌刷新失败");
        }
    }
}
