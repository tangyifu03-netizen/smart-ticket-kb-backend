package com.tangyifu.ticketkb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tangyifu.ticketkb.common.BusinessException;
import com.tangyifu.ticketkb.dto.ArticleRequest;
import com.tangyifu.ticketkb.entity.KnowledgeArticle;
import com.tangyifu.ticketkb.mapper.KnowledgeArticleMapper;
import com.tangyifu.ticketkb.service.KnowledgeService;
import com.tangyifu.ticketkb.service.LogService;
import com.tangyifu.ticketkb.util.CurrentUser;
import com.tangyifu.ticketkb.util.RedisKeys;
import com.tangyifu.ticketkb.util.UserContext;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class KnowledgeServiceImpl implements KnowledgeService {
    private final KnowledgeArticleMapper articleMapper;
    private final StringRedisTemplate redisTemplate;
    private final LogService logService;

    public KnowledgeServiceImpl(KnowledgeArticleMapper articleMapper, StringRedisTemplate redisTemplate, LogService logService) {
        this.articleMapper = articleMapper;
        this.redisTemplate = redisTemplate;
        this.logService = logService;
    }

    @Override
    public Long create(ArticleRequest request) {
        CurrentUser user = UserContext.get();
        if (!user.isHandler()) {
            throw new BusinessException(403, "只有处理人或管理员可以创建知识库文章");
        }
        KnowledgeArticle article = new KnowledgeArticle();
        fill(article, request);
        article.setAuthorId(user.id());
        article.setViewCount(0);
        articleMapper.insert(article);
        logService.record(user.id(), "KNOWLEDGE", "CREATE", "创建知识库：" + article.getTitle(), null);
        return article.getId();
    }

    @Override
    public IPage<KnowledgeArticle> page(Integer page, Integer size, String keyword, String category) {
        LambdaQueryWrapper<KnowledgeArticle> wrapper = new LambdaQueryWrapper<KnowledgeArticle>()
                .eq(KnowledgeArticle::getPublished, 1)
                .eq(StringUtils.hasText(category), KnowledgeArticle::getCategory, category)
                .and(StringUtils.hasText(keyword), w -> w.like(KnowledgeArticle::getTitle, keyword).or().like(KnowledgeArticle::getContent, keyword).or().like(KnowledgeArticle::getTags, keyword))
                .orderByDesc(KnowledgeArticle::getUpdatedAt);
        return articleMapper.selectPage(Page.of(page, size), wrapper);
    }

    @Override
    public KnowledgeArticle detail(Long id) {
        KnowledgeArticle article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        redisTemplate.opsForValue().increment(RedisKeys.hotArticle(id));
        article.setViewCount(article.getViewCount() + 1);
        articleMapper.updateById(article);
        return article;
    }

    @Override
    public void update(Long id, ArticleRequest request) {
        CurrentUser user = UserContext.get();
        if (!user.isHandler()) {
            throw new BusinessException(403, "只有处理人或管理员可以更新知识库文章");
        }
        KnowledgeArticle article = articleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException("文章不存在");
        }
        fill(article, request);
        articleMapper.updateById(article);
        logService.record(user.id(), "KNOWLEDGE", "UPDATE", "更新知识库：" + id, null);
    }

    @Override
    public void delete(Long id) {
        CurrentUser user = UserContext.get();
        if (!user.isHandler()) {
            throw new BusinessException(403, "只有处理人或管理员可以删除知识库文章");
        }
        articleMapper.deleteById(id);
        logService.record(user.id(), "KNOWLEDGE", "DELETE", "删除知识库：" + id, null);
    }

    private void fill(KnowledgeArticle article, ArticleRequest request) {
        article.setTitle(request.title());
        article.setContent(request.content());
        article.setCategory(request.category());
        article.setTags(request.tags());
        article.setPublished(request.published() == null ? 1 : request.published());
    }
}
