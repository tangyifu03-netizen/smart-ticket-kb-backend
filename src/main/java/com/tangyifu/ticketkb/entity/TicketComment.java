package com.tangyifu.ticketkb.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ticket_comment")
public class TicketComment {
    private Long id;
    private Long ticketId;
    private Long userId;
    private String content;
    private LocalDateTime createdAt;
    private Integer deleted;
}
