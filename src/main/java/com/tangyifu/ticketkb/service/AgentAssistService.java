package com.tangyifu.ticketkb.service;

import com.tangyifu.ticketkb.dto.AgentSuggestion;

public interface AgentAssistService {
    AgentSuggestion suggestForTicket(Long ticketId);
}
