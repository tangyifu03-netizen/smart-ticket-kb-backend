package com.tangyifu.ticketkb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tangyifu.ticketkb.common.BusinessException;
import com.tangyifu.ticketkb.dto.CommentRequest;
import com.tangyifu.ticketkb.dto.TicketCreateRequest;
import com.tangyifu.ticketkb.dto.TicketUpdateRequest;
import com.tangyifu.ticketkb.entity.Ticket;
import com.tangyifu.ticketkb.entity.TicketComment;
import com.tangyifu.ticketkb.mapper.TicketCommentMapper;
import com.tangyifu.ticketkb.mapper.TicketMapper;
import com.tangyifu.ticketkb.service.LogService;
import com.tangyifu.ticketkb.service.TicketService;
import com.tangyifu.ticketkb.util.CurrentUser;
import com.tangyifu.ticketkb.util.UserContext;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;

@Service
public class TicketServiceImpl implements TicketService {
    private static final Set<String> STATUS = Set.of("OPEN", "ASSIGNED", "PROCESSING", "RESOLVED", "CLOSED");

    private final TicketMapper ticketMapper;
    private final TicketCommentMapper ticketCommentMapper;
    private final LogService logService;

    public TicketServiceImpl(TicketMapper ticketMapper, TicketCommentMapper ticketCommentMapper, LogService logService) {
        this.ticketMapper = ticketMapper;
        this.ticketCommentMapper = ticketCommentMapper;
        this.logService = logService;
    }

    @Override
    public Long create(TicketCreateRequest request) {
        CurrentUser user = UserContext.get();
        Ticket ticket = new Ticket();
        ticket.setTitle(request.title());
        ticket.setContent(request.content());
        ticket.setCategory(request.category());
        ticket.setPriority(StringUtils.hasText(request.priority()) ? request.priority() : "MEDIUM");
        ticket.setStatus("OPEN");
        ticket.setCreatorId(user.id());
        ticketMapper.insert(ticket);
        logService.record(user.id(), "TICKET", "CREATE", "创建工单：" + ticket.getTitle(), null);
        return ticket.getId();
    }

    @Override
    public IPage<Ticket> page(Integer page, Integer size, String status, String keyword) {
        CurrentUser user = UserContext.get();
        LambdaQueryWrapper<Ticket> wrapper = new LambdaQueryWrapper<Ticket>()
                .eq(StringUtils.hasText(status), Ticket::getStatus, status)
                .and(StringUtils.hasText(keyword), w -> w.like(Ticket::getTitle, keyword).or().like(Ticket::getContent, keyword))
                .orderByDesc(Ticket::getUpdatedAt);
        if (!user.isHandler()) {
            wrapper.eq(Ticket::getCreatorId, user.id());
        }
        return ticketMapper.selectPage(Page.of(page, size), wrapper);
    }

    @Override
    public Ticket detail(Long id) {
        Ticket ticket = ticketMapper.selectById(id);
        if (ticket == null) {
            throw new BusinessException("工单不存在");
        }
        CurrentUser user = UserContext.get();
        if (!user.isHandler() && !ticket.getCreatorId().equals(user.id())) {
            throw new BusinessException(403, "无权查看该工单");
        }
        return ticket;
    }

    @Override
    public void update(Long id, TicketUpdateRequest request) {
        Ticket ticket = detail(id);
        CurrentUser user = UserContext.get();
        if (!user.isHandler() && !ticket.getCreatorId().equals(user.id())) {
            throw new BusinessException(403, "无权修改该工单");
        }
        if (StringUtils.hasText(request.title())) ticket.setTitle(request.title());
        if (StringUtils.hasText(request.content())) ticket.setContent(request.content());
        if (StringUtils.hasText(request.category())) ticket.setCategory(request.category());
        if (StringUtils.hasText(request.priority())) ticket.setPriority(request.priority());
        if (StringUtils.hasText(request.status())) validateAndSetStatus(ticket, request.status());
        if (request.assigneeId() != null) ticket.setAssigneeId(request.assigneeId());
        if (StringUtils.hasText(request.solution())) ticket.setSolution(request.solution());
        ticketMapper.updateById(ticket);
        logService.record(user.id(), "TICKET", "UPDATE", "更新工单：" + id, null);
    }

    @Override
    public void assign(Long id, Long assigneeId) {
        CurrentUser user = UserContext.get();
        if (!user.isHandler()) {
            throw new BusinessException(403, "只有处理人或管理员可以指派工单");
        }
        Ticket ticket = detail(id);
        ticket.setAssigneeId(assigneeId);
        ticket.setStatus("ASSIGNED");
        ticketMapper.updateById(ticket);
        logService.record(user.id(), "TICKET", "ASSIGN", "指派工单：" + id + " -> " + assigneeId, null);
    }

    @Override
    public void changeStatus(Long id, String status, String solution) {
        CurrentUser user = UserContext.get();
        if (!user.isHandler()) {
            throw new BusinessException(403, "只有处理人或管理员可以流转状态");
        }
        Ticket ticket = detail(id);
        validateAndSetStatus(ticket, status);
        if (StringUtils.hasText(solution)) {
            ticket.setSolution(solution);
        }
        ticketMapper.updateById(ticket);
        logService.record(user.id(), "TICKET", "STATUS", "工单状态流转：" + id + " -> " + status, null);
    }

    @Override
    public Long comment(Long id, CommentRequest request) {
        detail(id);
        CurrentUser user = UserContext.get();
        TicketComment comment = new TicketComment();
        comment.setTicketId(id);
        comment.setUserId(user.id());
        comment.setContent(request.content());
        ticketCommentMapper.insert(comment);
        logService.record(user.id(), "TICKET", "COMMENT", "评论工单：" + id, null);
        return comment.getId();
    }

    @Override
    public List<TicketComment> comments(Long id) {
        detail(id);
        return ticketCommentMapper.selectList(new LambdaQueryWrapper<TicketComment>()
                .eq(TicketComment::getTicketId, id)
                .orderByAsc(TicketComment::getCreatedAt));
    }

    private void validateAndSetStatus(Ticket ticket, String status) {
        if (!STATUS.contains(status)) {
            throw new BusinessException("状态不合法，可选值：" + STATUS);
        }
        ticket.setStatus(status);
    }
}
