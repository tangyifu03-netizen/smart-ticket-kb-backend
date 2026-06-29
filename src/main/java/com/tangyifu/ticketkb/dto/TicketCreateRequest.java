package com.tangyifu.ticketkb.dto;

import jakarta.validation.constraints.NotBlank;

public record TicketCreateRequest(@NotBlank String title, @NotBlank String content, @NotBlank String category, String priority) {
}
