package com.tangyifu.ticketkb.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tangyifu.ticketkb.dto.CommentRequest;
import com.tangyifu.ticketkb.dto.TicketCreateRequest;
import com.tangyifu.ticketkb.dto.TicketUpdateRequest;
import com.tangyifu.ticketkb.entity.Ticket;
import com.tangyifu.ticketkb.entity.TicketComment;

import java.util.List;

public interface TicketService {
    Long create(TicketCreateRequest request);

    IPage<Ticket> page(Integer page, Integer size, String status, String keyword);

    Ticket detail(Long id);

    void update(Long id, TicketUpdateRequest request);

    void assign(Long id, Long assigneeId);

    void changeStatus(Long id, String status, String solution);

    Long comment(Long id, CommentRequest request);

    List<TicketComment> comments(Long id);
}
