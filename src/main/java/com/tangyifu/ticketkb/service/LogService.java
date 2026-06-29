package com.tangyifu.ticketkb.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.tangyifu.ticketkb.entity.OperationLog;

public interface LogService {
    void record(Long userId, String module, String action, String detail, String ip);

    IPage<OperationLog> page(Integer page, Integer size, String module);
}
