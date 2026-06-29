package com.tangyifu.ticketkb.dto;

import java.util.Map;

public record DashboardSummary(
        Long totalTickets,
        Long openTickets,
        Long processingTickets,
        Long resolvedTickets,
        Long knowledgeArticles,
        Long operationLogs,
        Map<String, Long> ticketStatusDistribution
) {
}
