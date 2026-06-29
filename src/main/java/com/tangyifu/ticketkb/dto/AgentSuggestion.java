package com.tangyifu.ticketkb.dto;

import java.util.List;

public record AgentSuggestion(
        String summary,
        List<String> possibleCauses,
        List<String> suggestedSteps,
        List<String> testCases,
        String knowledgeDraft,
        String source,
        String workflowRunId
) {
}
