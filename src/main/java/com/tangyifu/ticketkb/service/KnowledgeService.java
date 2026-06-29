package com.tangyifu.ticketkb.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tangyifu.ticketkb.dto.ArticleRequest;
import com.tangyifu.ticketkb.entity.KnowledgeArticle;

public interface KnowledgeService {
    Long create(ArticleRequest request);

    IPage<KnowledgeArticle> page(Integer page, Integer size, String keyword, String category);

    KnowledgeArticle detail(Long id);

    void update(Long id, ArticleRequest request);

    void delete(Long id);
}
