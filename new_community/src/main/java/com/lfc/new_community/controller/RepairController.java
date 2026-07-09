package com.lfc.new_community.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lfc.new_community.annotation.LogAnnotation;
import com.lfc.new_community.util.Result;
import com.lfc.new_community.entity.Repair;
import com.lfc.new_community.form.RepairAddForm;
import com.lfc.new_community.form.RepairAssignForm;
import com.lfc.new_community.form.RepairFinishForm;
import com.lfc.new_community.form.RepairListForm;
import com.lfc.new_community.service.RepairService;
import com.lfc.new_community.vo.PageVO;
import com.lfc.new_community.vo.RepairVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "物业管理-报修管理")
@RestController
@RequestMapping
public class RepairController {

    @Autowired
    private RepairService repairService;

    @Operation(summary = "报修列表查询")
    @GetMapping("/repair/list")
    public Result<PageVO<RepairVO>> list(@ModelAttribute RepairListForm form) {
        IPage<RepairVO> page = repairService.pageList(form);
        PageVO<RepairVO> pageVO = new PageVO<>();
        pageVO.setList(page.getRecords());
        pageVO.setTotal(page.getTotal());
        return Result.success(pageVO);
    }

    @Operation(summary = "报修详情")
    @GetMapping("/repair/{id}")
    public Result<Repair> detail(@PathVariable Long id) {
        return Result.success(repairService.getById(id));
    }

    @Operation(summary = "新增报修")
    @LogAnnotation(value = "新增报修", type = 2)
    @PostMapping("/repair/add")
    public Result<Void> add(@ModelAttribute @Valid RepairAddForm form) {
        repairService.createWithImages(form);
        return Result.success();
    }

    @Operation(summary = "编辑报修")
    @LogAnnotation(value = "编辑报修", type = 3)
    @PutMapping("/repair/update")
    public Result<Void> update(@RequestBody Repair repair) {
        repairService.updateById(repair);
        return Result.success();
    }

    @Operation(summary = "删除报修")
    @LogAnnotation(value = "删除报修", type = 4)
    @DeleteMapping("/repair/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        repairService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "派单")
    @LogAnnotation(value = "报修派单", type = 3)
    @PutMapping("/repair/assign")
    public Result<Void> assign(@RequestBody @Valid RepairAssignForm form) {
        repairService.assign(form);
        return Result.success();
    }

    @Operation(summary = "完成报修")
    @LogAnnotation(value = "完成报修", type = 3)
    @PutMapping("/repair/finish")
    public Result<Void> finish(@RequestBody @Valid RepairFinishForm form) {
        repairService.finish(form);
        return Result.success();
    }
}
