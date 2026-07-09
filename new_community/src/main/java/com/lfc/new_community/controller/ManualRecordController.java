package com.lfc.new_community.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lfc.new_community.util.Result;
import com.lfc.new_community.entity.ManualRecord;
import com.lfc.new_community.service.ManualRecordService;
import com.lfc.new_community.vo.PageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "门禁-人工登记")
@RestController
@RequestMapping
public class ManualRecordController {

    @Autowired
    private ManualRecordService manualRecordService;

    @Operation(summary = "人工登记列表")
    @GetMapping("/manual/list")
    public Result<PageVO<ManualRecord>> list(
            @RequestParam(defaultValue = "1") Long pageNo,
            @RequestParam(defaultValue = "10") Long pageSize) {
        LambdaQueryWrapper<ManualRecord> qw = new LambdaQueryWrapper<>();
        qw.orderByDesc(ManualRecord::getPassTime);
        Page<ManualRecord> page = new Page<>(pageNo, pageSize);
        IPage<ManualRecord> result = manualRecordService.page(page, qw);
        PageVO<ManualRecord> pageVO = new PageVO<>();
        pageVO.setList(result.getRecords());
        pageVO.setTotal(result.getTotal());
        return Result.success(pageVO);
    }
}
