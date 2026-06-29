package com.tangyifu.ticketkb.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("ticket")
public class Ticket {
    private Long id;
    private String title;
    private String content;
    private String category;
    private String priority;
    private String status;
    private Long creatorId;
    private Long assigneeId;
    private String solution;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer deleted;
}
