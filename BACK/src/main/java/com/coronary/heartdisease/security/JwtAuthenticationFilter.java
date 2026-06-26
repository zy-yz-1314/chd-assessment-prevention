package com.coronary.heartdisease.security;

import com.coronary.heartdisease.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT认证过滤器
 * 
 * @author System
 * @version 1.0.0
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        // 跳过OPTIONS预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }
        
        final String authHeader = request.getHeader("Authorization");
        final String userIdHeader = request.getHeader("X-User-Id");
        
        String token = null;
        String userId = null;

        // 提取JWT令牌
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            try {
                userId = jwtUtil.getUserIdFromToken(token);
            } catch (Exception e) {
                log.error("JWT令牌解析失败", e);
            }
        }

        // 验证令牌和用户ID
        // 支持两种认证方式：
        // 1. JWT Token (Authorization: Bearer <token>)
        // 2. X-User-Id 请求头（用于部分接口，如聊天、分析等）
        if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // 如果有 JWT token，验证 token
            if (token != null && jwtUtil.validateToken(token, userId)) {
                try {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(userId);
                    UsernamePasswordAuthenticationToken authToken = 
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.debug("JWT认证成功，用户ID: {}", userId);
                } catch (Exception e) {
                    log.error("用户认证失败", e);
                }
            }
        } else if (userIdHeader != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // 如果只有 X-User-Id，尝试加载用户信息（用于部分允许的接口）
            try {
                UserDetails userDetails = userDetailsService.loadUserByUsername(userIdHeader);
                UsernamePasswordAuthenticationToken authToken = 
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
                log.debug("X-User-Id认证成功，用户ID: {}", userIdHeader);
            } catch (Exception e) {
                log.debug("X-User-Id认证失败，用户ID: {} - {}", userIdHeader, e.getMessage());
                // 不抛出异常，允许请求继续（由接口自己处理权限）
            }
        }

        filterChain.doFilter(request, response);
    }
}
