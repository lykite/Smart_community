package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lfc.new_community.entity.OperationLog;
import com.lfc.new_community.mapper.OperationLogMapper;
import com.lfc.new_community.service.OperationLogService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {

    @Async
    @Override
    public void asyncSave(OperationLog log) {
        this.save(log);
    }

    @Override
    public IPage<OperationLog> pageList(String operation, String username, Integer status, LocalDateTime startTime, LocalDateTime endTime, Long pageNo, Long pageSize) {
        LambdaQueryWrapper<OperationLog> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(operation)) {
            qw.like(OperationLog::getOperation, operation);
        }
        if (StringUtils.hasText(username)) {
            qw.like(OperationLog::getUsername, username);
        }
        if (status != null) {
            qw.eq(OperationLog::getStatus, status);
        }
        if (startTime != null) {
            qw.ge(OperationLog::getCreateTime, startTime);
        }
        if (endTime != null) {
            qw.le(OperationLog::getCreateTime, endTime);
        }
        qw.orderByDesc(OperationLog::getCreateTime);
        Page<OperationLog> page = new Page<>(pageNo, pageSize);
        return this.page(page, qw);
    }
}
