package com.lfc.new_community.controller;

import com.lfc.new_community.util.Result;
import com.lfc.new_community.service.DashboardService;
import com.lfc.new_community.service.InOutRecordService;
import com.lfc.new_community.service.RepairService;
import com.lfc.new_community.vo.DashboardVO;
import com.lfc.new_community.vo.InOutRecordVO;
import com.lfc.new_community.vo.RepairVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "首页-数据看板")
@RestController
@RequestMapping
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private InOutRecordService inOutRecordService;

    @Autowired
    private RepairService repairService;

    @Operation(summary = "看板统计数据")
    @GetMapping("/dashboard/statistics")
    public Result<DashboardVO> statistics() {
        return Result.success(dashboardService.getStatistics());
    }

    @Operation(summary = "最新通行记录")
    @GetMapping("/dashboard/latest-records")
    public Result<List<InOutRecordVO>> latestRecords() {
        return Result.success(inOutRecordService.latestRecords(6));
    }

    @Operation(summary = "待处理报修")
    @GetMapping("/dashboard/pending-repairs")
    public Result<List<RepairVO>> pendingRepairs() {
        return Result.success(dashboardService.pendingRepairs(6));
    }
}
