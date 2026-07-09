package com.lfc.new_community.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lfc.new_community.annotation.LogAnnotation;
import com.lfc.new_community.util.Result;
import com.lfc.new_community.entity.OperationLog;
import com.lfc.new_community.service.OperationLogService;
import com.lfc.new_community.vo.PageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Tag(name = "系统-日志管理")
@RestController
@RequestMapping
public class LogController {

    @Autowired
    private OperationLogService operationLogService;

    @Operation(summary = "操作日志列表")
    @GetMapping("/log/list")
    public Result<PageVO<OperationLog>> list(
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime,
            @RequestParam(defaultValue = "1") Long pageNo,
            @RequestParam(defaultValue = "10") Long pageSize) {
        IPage<OperationLog> page = operationLogService.pageList(operation, username, status, startTime, endTime, pageNo, pageSize);
        PageVO<OperationLog> pageVO = new PageVO<>();
        pageVO.setList(page.getRecords());
        pageVO.setTotal(page.getTotal());
        return Result.success(pageVO);
    }

    @Operation(summary = "清空日志")
    @LogAnnotation(value = "清空日志", type = 4)
    @DeleteMapping("/log/clear")
    public Result<Void> clear() {
        operationLogService.remove(null);
        return Result.success();
    }
}
