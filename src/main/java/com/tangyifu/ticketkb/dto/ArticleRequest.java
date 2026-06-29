package com.tangyifu.ticketkb.dto;

import jakarta.validation.constraints.NotBlank;

public record ArticleRequest(@NotBlank String title, @NotBlank String content, @NotBlank String category, String tags, Integer published) {
}
