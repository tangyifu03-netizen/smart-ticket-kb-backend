package com.tangyifu.ticketkb.controller;

import com.tangyifu.ticketkb.common.ApiResponse;
import com.tangyifu.ticketkb.dto.AgentSuggestion;
import com.tangyifu.ticketkb.service.AgentAssistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Dify / AI Agent 辅助模块")
@RestController
@RequestMapping("/agent")
public class AgentAssistController {
    private final AgentAssistService agentAssistService;

    public AgentAssistController(AgentAssistService agentAssistService) {
        this.agentAssistService = agentAssistService;
    }

    @Operation(summary = "调用 Dify 工作流生成工单排查建议、测试用例和知识库草稿")
    @GetMapping("/tickets/{ticketId}/suggestion")
    public ApiResponse<AgentSuggestion> suggest(@PathVariable Long ticketId) {
        return ApiResponse.ok(agentAssistService.suggestForTicket(ticketId));
    }
}
