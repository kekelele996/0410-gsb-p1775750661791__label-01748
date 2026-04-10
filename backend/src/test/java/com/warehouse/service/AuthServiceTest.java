package com.warehouse.service;

import cn.hutool.crypto.digest.BCrypt;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 认证服务测试类
 */
class AuthServiceTest {

    @Test
    @DisplayName("BCrypt密码加密验证")
    void testBCryptPassword() {
        String rawPassword = "admin123";
        String hashedPassword = BCrypt.hashpw(rawPassword);
        
        assertTrue(BCrypt.checkpw(rawPassword, hashedPassword));
        assertFalse(BCrypt.checkpw("wrongPassword", hashedPassword));
    }

    @Test
    @DisplayName("BCrypt哈希格式验证")
    void testBCryptHashFormat() {
        String hashedPassword = BCrypt.hashpw("test123");
        
        assertTrue(hashedPassword.startsWith("$2a$"));
        assertEquals(60, hashedPassword.length());
    }
}
