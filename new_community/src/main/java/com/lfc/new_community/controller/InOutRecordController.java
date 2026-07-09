package com.lfc.new_community.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lfc.new_community.annotation.LogAnnotation;
import com.lfc.new_community.util.Result;
import com.lfc.new_community.entity.InOutRecord;
import com.lfc.new_community.entity.ManualRecord;
import com.lfc.new_community.form.InOutListForm;
import com.lfc.new_community.service.InOutRecordService;
import com.lfc.new_community.service.ManualRecordService;
import com.lfc.new_community.vo.InOutRecordVO;
import com.lfc.new_community.vo.PageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Tag(name = "门禁-通行记录")
@RestController
@RequestMapping
public class InOutRecordController {

    @Autowired
    private InOutRecordService inOutRecordService;

    @Autowired
    private ManualRecordService manualRecordService;

    @Operation(summary = "通行记录列表")
    @GetMapping("/inout/list")
    public Result<PageVO<InOutRecordVO>> list(
            @RequestParam(required = false) String deviceName,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String userType,
            @RequestParam(required = false) String passType,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime,
            @RequestParam(defaultValue = "1") Long pageNo,
            @RequestParam(defaultValue = "10") Long pageSize) {
        InOutListForm form = new InOutListForm();
        form.setDeviceName(deviceName);
        form.setUserName(userName);
        form.setUserType(userType);
        form.setPassType(passType);
        form.setDirection(direction);
        form.setStatus(status);
        form.setStartTime(startTime);
        form.setEndTime(endTime);
        form.setPageNo(pageNo);
        form.setPageSize(pageSize);
        IPage<InOutRecordVO> page = inOutRecordService.pageList(form);
        PageVO<InOutRecordVO> pageVO = new PageVO<>();
        pageVO.setList(page.getRecords());
        pageVO.setTotal(page.getTotal());
        return Result.success(pageVO);
    }

    @Operation(summary = "最新通行记录")
    @GetMapping("/inout/latest")
    public Result<List<InOutRecordVO>> latest(@RequestParam(defaultValue = "6") Integer limit) {
        return Result.success(inOutRecordService.latestRecords(limit));
    }

    @Operation(summary = "手动登记通行")
    @LogAnnotation(value = "手动登记通行", type = 2)
    @PostMapping("/inout/manual")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> manual(@RequestBody InOutRecord inOutRecord) {
        inOutRecord.setPassType("manual");
        inOutRecord.setPassTime(LocalDateTime.now());
        inOutRecordService.save(inOutRecord);
        ManualRecord manualRecord = new ManualRecord();
        manualRecord.setDeviceName(inOutRecord.getDeviceName());
        manualRecord.setUserName(inOutRecord.getUserName());
        manualRecord.setUserType(inOutRecord.getUserType());
        manualRecord.setPassTime(inOutRecord.getPassTime());
        manualRecord.setDirection(inOutRecord.getDirection());
        manualRecordService.save(manualRecord);
        return Result.success();
    }

    @Operation(summary = "通行记录导出")
    @GetMapping("/inout/export")
    public Result<String> export() {
        return Result.success("导出");
    }
}
