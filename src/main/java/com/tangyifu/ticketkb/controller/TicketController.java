package com.tangyifu.ticketkb.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tangyifu.ticketkb.common.ApiResponse;
import com.tangyifu.ticketkb.dto.CommentRequest;
import com.tangyifu.ticketkb.dto.TicketCreateRequest;
import com.tangyifu.ticketkb.dto.TicketUpdateRequest;
import com.tangyifu.ticketkb.entity.Ticket;
import com.tangyifu.ticketkb.entity.TicketComment;
import com.tangyifu.ticketkb.service.TicketService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "工单模块")
@RestController
@RequestMapping("/tickets")
public class TicketController {
    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @Operation(summary = "提交工单")
    @PostMapping
    public ApiResponse<Long> create(@Valid @RequestBody TicketCreateRequest request) {
        return ApiResponse.ok(ticketService.create(request));
    }

    @Operation(summary = "分页查询工单，普通用户只能看自己的工单")
    @GetMapping
    public ApiResponse<IPage<Ticket>> page(@RequestParam(defaultValue = "1") Integer page,
                                           @RequestParam(defaultValue = "10") Integer size,
                                           String status,
                                           String keyword) {
        return ApiResponse.ok(ticketService.page(page, size, status, keyword));
    }

    @Operation(summary = "工单详情")
    @GetMapping("/{id}")
    public ApiResponse<Ticket> detail(@PathVariable Long id) {
        return ApiResponse.ok(ticketService.detail(id));
    }

    @Operation(summary = "更新工单基础信息")
    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @RequestBody TicketUpdateRequest request) {
        ticketService.update(id, request);
        return ApiResponse.ok();
    }

    @Operation(summary = "指派工单处理人")
    @PutMapping("/{id}/assign/{assigneeId}")
    public ApiResponse<Void> assign(@PathVariable Long id, @PathVariable Long assigneeId) {
        ticketService.assign(id, assigneeId);
        return ApiResponse.ok();
    }

    @Operation(summary = "工单状态流转")
    @PutMapping("/{id}/status")
    public ApiResponse<Void> status(@PathVariable Long id, @RequestBody TicketUpdateRequest request) {
        ticketService.changeStatus(id, request.status(), request.solution());
        return ApiResponse.ok();
    }

    @Operation(summary = "新增工单评论")
    @PostMapping("/{id}/comments")
    public ApiResponse<Long> comment(@PathVariable Long id, @Valid @RequestBody CommentRequest request) {
        return ApiResponse.ok(ticketService.comment(id, request));
    }

    @Operation(summary = "查询工单评论")
    @GetMapping("/{id}/comments")
    public ApiResponse<List<TicketComment>> comments(@PathVariable Long id) {
        return ApiResponse.ok(ticketService.comments(id));
    }
}
