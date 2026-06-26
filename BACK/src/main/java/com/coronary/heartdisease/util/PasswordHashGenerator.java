package com.coronary.heartdisease.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码哈希生成工具
 * 用于生成 BCrypt 密码哈希，便于创建测试用户或重置密码
 * 
 * 使用方法：
 * 1. 运行 main 方法
 * 2. 输入要加密的密码
 * 3. 复制生成的哈希值到数据库
 * 
 * @author System
 * @version 1.0.0
 */
public class PasswordHashGenerator {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 默认测试密码
        String[] testPasswords = {"123456", "admin123", "password", "test123"};
        
        System.out.println("========================================");
        System.out.println("BCrypt Password Hash Generator");
        System.out.println("========================================");
        System.out.println();
        
        // 生成常用测试密码的哈希
        for (String password : testPasswords) {
            String hash = encoder.encode(password);
            System.out.println("Password: " + password);
            System.out.println("Hash: " + hash);
            System.out.println();
        }
        
        // 如果提供了命令行参数，生成指定密码的哈希
        if (args.length > 0) {
            String customPassword = args[0];
            String hash = encoder.encode(customPassword);
            System.out.println("Custom Password: " + customPassword);
            System.out.println("Hash: " + hash);
            System.out.println();
        }
        
        System.out.println("========================================");
        System.out.println("Usage in SQL:");
        System.out.println("UPDATE users SET password_hash = '<hash>' WHERE username = 'testuser';");
        System.out.println("========================================");
    }
    
    /**
     * 生成指定密码的 BCrypt 哈希
     */
    public static String generateHash(String password) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        return encoder.encode(password);
    }
}

