package com.tangyifu.ticketkb.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tangyifu.ticketkb.config.DifyProperties;
import com.tangyifu.ticketkb.dto.AgentSuggestion;
import com.tangyifu.ticketkb.entity.Ticket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.util.StringUtils;

@Component
public class DifyWorkflowClient {
    private static final Logger log = LoggerFactory.getLogger(DifyWorkflowClient.class);

    private final DifyProperties properties;
    private final ObjectMapper objectMapper;

    public DifyWorkflowClient(DifyProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public Optional<AgentSuggestion> suggestForTicket(Ticket ticket, String userId) {
        if (!properties.isAvailable()) {
            return Optional.empty();
        }
        try {
            RestClient restClient = createClient();
            Map<String, Object> request = Map.of(
                    "inputs", Map.of(
                            "ticket_id", String.valueOf(ticket.getId()),
                            "title", ticket.getTitle(),
                            "content", ticket.getContent(),
                            "category", ticket.getCategory(),
                            "priority", ticket.getPriority(),
                            "status", ticket.getStatus(),
                            "query", buildQuery(ticket)
                    ),
                    "response_mode", "blocking",
                    "user", userId
            );
            JsonNode response = restClient.post()
                    .uri(workflowRunPath())
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(JsonNode.class);
            return Optional.ofNullable(toSuggestion(response));
        } catch (Exception ex) {
            log.warn("Dify workflow call failed, fallback to local suggestion. reason={}", ex.getMessage());
            return Optional.empty();
        }
    }

    private RestClient createClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        int timeout = (int) Duration.ofSeconds(properties.getTimeoutSeconds()).toMillis();
        factory.setConnectTimeout(timeout);
        factory.setReadTimeout(timeout);
        return RestClient.builder()
                .baseUrl(trimTrailingSlash(properties.getBaseUrl()))
                .requestFactory(factory)
                .build();
    }

    private AgentSuggestion toSuggestion(JsonNode response) {
        JsonNode data = response.path("data");
        JsonNode outputs = data.path("outputs");
        JsonNode structuredOutput = outputs.path("structured_output");
        if (structuredOutput.isObject()) {
            outputs = structuredOutput;
        } else {
            outputs = parseJsonTextOutput(outputs).orElse(outputs);
        }
        String summary = text(outputs, "summary", firstText(outputs, "result", "output", "answer"));
        List<String> causes = list(outputs, "possibleCauses", "possible_causes", "causes");
        List<String> steps = list(outputs, "suggestedSteps", "suggested_steps", "steps");
        List<String> testCases = list(outputs, "testCases", "test_cases");
        String draft = text(outputs, "knowledgeDraft", text(outputs, "knowledge_draft", ""));
        String workflowRunId = firstText(response, "workflow_run_id");
        if (workflowRunId.isBlank()) {
            workflowRunId = firstText(data, "id");
        }
        return new AgentSuggestion(
                summary,
                causes,
                steps,
                testCases,
                draft,
                "DIFY_WORKFLOW",
                workflowRunId
        );
    }

    private String workflowRunPath() {
        if (StringUtils.hasText(properties.getWorkflowId())) {
            return "/workflows/" + properties.getWorkflowId() + "/run";
        }
        return "/workflows/run";
    }

    private Optional<JsonNode> parseJsonTextOutput(JsonNode outputs) {
        String text = firstText(outputs, "text", "result", "output", "answer");
        if (text.isBlank()) {
            return Optional.empty();
        }
        try {
            JsonNode parsed = objectMapper.readTree(text);
            return parsed.isObject() ? Optional.of(parsed) : Optional.empty();
        } catch (Exception ex) {
            return Optional.empty();
        }
    }

    private String buildQuery(Ticket ticket) {
        return "请作为后端值班工程师分析这个工单，输出摘要、可能原因、排查步骤、测试用例和知识库草稿。"
                + "标题：" + ticket.getTitle()
                + "；内容：" + ticket.getContent()
                + "；分类：" + ticket.getCategory()
                + "；优先级：" + ticket.getPriority()
                + "；状态：" + ticket.getStatus();
    }

    private List<String> list(JsonNode node, String... names) {
        for (String name : names) {
            JsonNode value = node.path(name);
            if (value.isArray()) {
                List<String> items = new ArrayList<>();
                value.forEach(item -> items.add(item.asText()));
                return items;
            }
            if (value.isTextual() && !value.asText().isBlank()) {
                return List.of(value.asText().split("\\n"));
            }
        }
        return List.of();
    }

    private String text(JsonNode node, String name, String fallback) {
        JsonNode value = node.path(name);
        return value.isMissingNode() || value.isNull() ? fallback : value.asText(fallback);
    }

    private String firstText(JsonNode node, String... names) {
        for (String name : names) {
            String value = text(node, name, "");
            if (!value.isBlank()) {
                return value;
            }
        }
        return "";
    }

    private String trimTrailingSlash(String url) {
        return url == null ? "" : url.replaceAll("/+$", "");
    }
}
