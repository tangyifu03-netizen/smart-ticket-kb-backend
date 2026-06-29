package com.tangyifu.ticketkb.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("knowledge_article")
public class KnowledgeArticle {
    private Long id;
    private String title;
    private String content;
    private String category;
    private String tags;
    private Long authorId;
    private Integer viewCount;
    private Integer published;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer deleted;
}
