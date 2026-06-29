package com.tangyifu.ticketkb.service.impl;

import com.tangyifu.ticketkb.client.DifyWorkflowClient;
import com.tangyifu.ticketkb.common.BusinessException;
import com.tangyifu.ticketkb.dto.AgentSuggestion;
import com.tangyifu.ticketkb.entity.Ticket;
import com.tangyifu.ticketkb.mapper.TicketMapper;
import com.tangyifu.ticketkb.service.AgentAssistService;
import com.tangyifu.ticketkb.util.UserContext;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AgentAssistServiceImpl implements AgentAssistService {
    private final TicketMapper ticketMapper;
    private final DifyWorkflowClient difyWorkflowClient;

    public AgentAssistServiceImpl(TicketMapper ticketMapper, DifyWorkflowClient difyWorkflowClient) {
        this.ticketMapper = ticketMapper;
        this.difyWorkflowClient = difyWorkflowClient;
    }

    @Override
    public AgentSuggestion suggestForTicket(Long ticketId) {
        if (!UserContext.get().isHandler()) {
            throw new BusinessException(403, "只有处理人或管理员可以使用 Agent 辅助分析");
        }
        Ticket ticket = ticketMapper.selectById(ticketId);
        if (ticket == null) {
            throw new BusinessException("工单不存在");
        }
        String userId = "handler-" + UserContext.get().id();
        return difyWorkflowClient.suggestForTicket(ticket, userId)
                .orElseGet(() -> localSuggestion(ticket));
    }

    private AgentSuggestion localSuggestion(Ticket ticket) {
        String summary = "围绕【" + ticket.getTitle() + "】进行后端排查，优先确认请求参数、权限 Token、数据库记录、缓存状态和服务日志。";
        List<String> causes = List.of(
                "请求参数缺失或格式不符合接口约定",
                "JWT 失效、角色权限不足或用户状态异常",
                "MySQL 数据状态不一致，导致状态流转失败",
                "Redis 缓存、验证码或限流 key 未及时清理",
                "业务异常未被前端正确展示"
        );
        List<String> steps = List.of(
                "在 Knife4j 中复现接口请求，保存请求参数和响应体",
                "检查 Authorization Header 和当前用户角色",
                "查询 ticket、ticket_comment、operation_log 相关记录",
                "检查 Redis 中验证码、热点文章或限流 key",
                "补充正常流程和异常流程测试用例，确认修复结果"
        );
        List<String> testCases = List.of(
                "普通用户创建工单后只能查看自己的工单",
                "处理人可以指派工单并将状态从 OPEN 流转到 PROCESSING",
                "无 Token 请求受保护接口时返回 401",
                "普通用户访问操作日志时返回 403",
                "知识库文章详情访问后热点计数增加"
        );
        String draft = "问题：" + ticket.getTitle() + "\\n处理思路：先复现请求，再检查 JWT、数据库状态和 Redis 缓存。\\n解决方案：根据日志定位具体异常，修复后补充接口测试用例并沉淀到知识库。";
        return new AgentSuggestion(summary, causes, steps, testCases, draft, "LOCAL_RULE_FALLBACK", "");
    }
}
