package com.lfc.new_community.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lfc.new_community.entity.OperationLog;

import java.time.LocalDateTime;

public interface OperationLogService extends IService<OperationLog> {

    void asyncSave(OperationLog log);

    IPage<OperationLog> pageList(String operation, String username, Integer status, LocalDateTime startTime, LocalDateTime endTime, Long pageNo, Long pageSize);
}
