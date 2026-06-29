package com.tangyifu.ticketkb.dto;

import java.util.List;

public record LoginResponse(String token, Long userId, String username, String realName, List<String> roles) {
}
