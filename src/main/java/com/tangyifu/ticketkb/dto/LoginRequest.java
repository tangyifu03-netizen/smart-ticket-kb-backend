package com.tangyifu.ticketkb.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(@NotBlank String username, @NotBlank String password, String captchaKey, String captchaCode) {
}
