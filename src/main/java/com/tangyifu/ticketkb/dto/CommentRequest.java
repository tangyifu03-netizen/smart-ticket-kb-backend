package com.tangyifu.ticketkb.dto;

import jakarta.validation.constraints.NotBlank;

public record CommentRequest(@NotBlank String content) {
}
