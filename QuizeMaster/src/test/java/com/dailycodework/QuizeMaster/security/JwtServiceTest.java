package com.dailycodework.QuizeMaster.security;

import com.dailycodework.QuizeMaster.entity.Role;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.entity.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 86400000L);
    }

    @Test
    @DisplayName("Generate Token - Successfully encodes userId, email, and role")
    void testGenerateAndExtractToken() {
        User user = User.builder()
                .id(101L)
                .name("Alice Admin")
                .email("admin@quizmaster.com")
                .password("encoded_pass")
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .build();

        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertEquals("admin@quizmaster.com", jwtService.extractUsername(token));
        assertEquals(101L, jwtService.extractUserId(token));
        assertEquals("ADMIN", jwtService.extractRole(token));
        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    @DisplayName("Token Validation - Invalid for Different User")
    void testTokenValidation_DifferentUser() {
        User user1 = User.builder().id(1L).email("user1@example.com").role(Role.STUDENT).build();
        User user2 = User.builder().id(2L).email("user2@example.com").role(Role.STUDENT).build();

        String token = jwtService.generateToken(user1);

        assertFalse(jwtService.isTokenValid(token, user2));
    }
}
