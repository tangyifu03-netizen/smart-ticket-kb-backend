package com.tangyifu.ticketkb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tangyifu.ticketkb.common.BusinessException;
import com.tangyifu.ticketkb.dto.DashboardSummary;
import com.tangyifu.ticketkb.entity.KnowledgeArticle;
import com.tangyifu.ticketkb.entity.OperationLog;
import com.tangyifu.ticketkb.entity.Ticket;
import com.tangyifu.ticketkb.mapper.KnowledgeArticleMapper;
import com.tangyifu.ticketkb.mapper.OperationLogMapper;
import com.tangyifu.ticketkb.mapper.TicketMapper;
import com.tangyifu.ticketkb.service.DashboardService;
import com.tangyifu.ticketkb.util.UserContext;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {
    private final TicketMapper ticketMapper;
    private final KnowledgeArticleMapper articleMapper;
    private final OperationLogMapper logMapper;

    public DashboardServiceImpl(TicketMapper ticketMapper, KnowledgeArticleMapper articleMapper, OperationLogMapper logMapper) {
        this.ticketMapper = ticketMapper;
        this.articleMapper = articleMapper;
        this.logMapper = logMapper;
    }

    @Override
    public DashboardSummary summary() {
        if (!UserContext.get().isHandler()) {
            throw new BusinessException(403, "只有处理人或管理员可以查看统计数据");
        }
        List<String> statuses = List.of("OPEN", "ASSIGNED", "PROCESSING", "RESOLVED", "CLOSED");
        Map<String, Long> distribution = new LinkedHashMap<>();
        for (String status : statuses) {
            distribution.put(status, ticketMapper.selectCount(new LambdaQueryWrapper<Ticket>().eq(Ticket::getStatus, status)));
        }
        return new DashboardSummary(
                ticketMapper.selectCount(null),
                distribution.get("OPEN"),
                distribution.get("PROCESSING"),
                distribution.get("RESOLVED"),
                articleMapper.selectCount(new LambdaQueryWrapper<KnowledgeArticle>().eq(KnowledgeArticle::getPublished, 1)),
                logMapper.selectCount(new LambdaQueryWrapper<OperationLog>()),
                distribution
        );
    }
}
