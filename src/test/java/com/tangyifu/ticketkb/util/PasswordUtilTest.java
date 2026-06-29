package com.tangyifu.ticketkb.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PasswordUtilTest {
    @Test
    void sha256ShouldMatchSeedPassword() {
        assertEquals("240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9", PasswordUtil.sha256("admin123"));
    }
}
