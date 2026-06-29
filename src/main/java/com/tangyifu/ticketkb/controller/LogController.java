package com.tangyifu.ticketkb.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tangyifu.ticketkb.common.ApiResponse;
import com.tangyifu.ticketkb.common.BusinessException;
import com.tangyifu.ticketkb.entity.OperationLog;
import com.tangyifu.ticketkb.service.LogService;
import com.tangyifu.ticketkb.util.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "操作日志模块")
@RestController
@RequestMapping("/logs")
public class LogController {
    private final LogService logService;

    public LogController(LogService logService) {
        this.logService = logService;
    }

    @Operation(summary = "分页查询操作日志，仅管理员可用")
    @GetMapping
    public ApiResponse<IPage<OperationLog>> page(@RequestParam(defaultValue = "1") Integer page,
                                                 @RequestParam(defaultValue = "10") Integer size,
                                                 String module) {
        if (!UserContext.get().isAdmin()) {
            throw new BusinessException(403, "只有管理员可以查看操作日志");
        }
        return ApiResponse.ok(logService.page(page, size, module));
    }
}
