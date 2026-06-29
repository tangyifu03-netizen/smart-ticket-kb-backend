package com.tangyifu.ticketkb.dto;

public record TicketUpdateRequest(String title, String content, String category, String priority, String status, Long assigneeId, String solution) {
}
