package com.tangyifu.ticketkb.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilTest {
    @Test
    void generateAndParseToken() {
        JwtUtil jwtUtil = new JwtUtil("smart-ticket-kb-demo-secret-key-change-in-production-2026", 24);
        String token = jwtUtil.generate(1L, "admin", List.of("ADMIN"));
        CurrentUser user = jwtUtil.parse(token);
        assertEquals(1L, user.id());
        assertEquals("admin", user.username());
        assertTrue(user.isAdmin());
    }
}
