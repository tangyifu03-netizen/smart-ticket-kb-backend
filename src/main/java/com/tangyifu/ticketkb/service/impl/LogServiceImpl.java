package com.tangyifu.ticketkb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tangyifu.ticketkb.entity.OperationLog;
import com.tangyifu.ticketkb.mapper.OperationLogMapper;
import com.tangyifu.ticketkb.service.LogService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class LogServiceImpl implements LogService {
    private final OperationLogMapper operationLogMapper;

    public LogServiceImpl(OperationLogMapper operationLogMapper) {
        this.operationLogMapper = operationLogMapper;
    }

    @Override
    public void record(Long userId, String module, String action, String detail, String ip) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setModule(module);
        log.setAction(action);
        log.setDetail(detail);
        log.setIp(ip);
        operationLogMapper.insert(log);
    }

    @Override
    public IPage<OperationLog> page(Integer page, Integer size, String module) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<OperationLog>()
                .eq(StringUtils.hasText(module), OperationLog::getModule, module)
                .orderByDesc(OperationLog::getCreatedAt);
        return operationLogMapper.selectPage(Page.of(page, size), wrapper);
    }
}
