package com.tangyifu.ticketkb.dto;

import jakarta.validation.constraints.NotBlank;

public record RegisterRequest(@NotBlank String username, @NotBlank String password, @NotBlank String realName, String email, String phone) {
}
