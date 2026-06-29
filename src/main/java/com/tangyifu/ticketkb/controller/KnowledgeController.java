package com.tangyifu.ticketkb.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tangyifu.ticketkb.common.ApiResponse;
import com.tangyifu.ticketkb.dto.ArticleRequest;
import com.tangyifu.ticketkb.entity.KnowledgeArticle;
import com.tangyifu.ticketkb.service.KnowledgeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "知识库模块")
@RestController
@RequestMapping("/knowledge")
public class KnowledgeController {
    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @Operation(summary = "创建知识库文章")
    @PostMapping
    public ApiResponse<Long> create(@Valid @RequestBody ArticleRequest request) {
        return ApiResponse.ok(knowledgeService.create(request));
    }

    @Operation(summary = "分页检索知识库")
    @GetMapping
    public ApiResponse<IPage<KnowledgeArticle>> page(@RequestParam(defaultValue = "1") Integer page,
                                                     @RequestParam(defaultValue = "10") Integer size,
                                                     String keyword,
                                                     String category) {
        return ApiResponse.ok(knowledgeService.page(page, size, keyword, category));
    }

    @Operation(summary = "文章详情，读取时写入 Redis 热点计数")
    @GetMapping("/{id}")
    public ApiResponse<KnowledgeArticle> detail(@PathVariable Long id) {
        return ApiResponse.ok(knowledgeService.detail(id));
    }

    @Operation(summary = "更新知识库文章")
    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody ArticleRequest request) {
        knowledgeService.update(id, request);
        return ApiResponse.ok();
    }

    @Operation(summary = "删除知识库文章")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        knowledgeService.delete(id);
        return ApiResponse.ok();
    }
}
