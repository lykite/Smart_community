package com.lfc.new_community.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lfc.new_community.annotation.LogAnnotation;
import com.lfc.new_community.util.Result;
import com.lfc.new_community.entity.Visitor;
import com.lfc.new_community.form.VisitorAddForm;
import com.lfc.new_community.form.VisitorListForm;
import com.lfc.new_community.service.VisitorService;
import com.lfc.new_community.vo.PageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "门禁-访客管理")
@RestController
@RequestMapping
public class VisitorController {

    @Autowired
    private VisitorService visitorService;

    @Operation(summary = "访客列表查询")
    @GetMapping("/visitor/list")
    public Result<PageVO<Visitor>> list(@ModelAttribute VisitorListForm form) {
        IPage<Visitor> page = visitorService.pageList(form);
        PageVO<Visitor> pageVO = new PageVO<>();
        pageVO.setList(page.getRecords());
        pageVO.setTotal(page.getTotal());
        return Result.success(pageVO);
    }

    @Operation(summary = "访客详情")
    @GetMapping("/visitor/{id}")
    public Result<Visitor> detail(@PathVariable Long id) {
        return Result.success(visitorService.getById(id));
    }

    @Operation(summary = "新增访客登记")
    @LogAnnotation(value = "新增访客登记", type = 2)
    @PostMapping("/visitor/add")
    public Result<Visitor> add(@RequestBody @Valid VisitorAddForm form) {
        return Result.success(visitorService.register(form));
    }

    @Operation(summary = "访客签离")
    @LogAnnotation(value = "访客签离", type = 3)
    @PutMapping("/visitor/leave/{id}")
    public Result<Void> leave(@PathVariable Long id) {
        visitorService.leave(id);
        return Result.success();
    }

    @Operation(summary = "删除访客记录")
    @LogAnnotation(value = "删除访客记录", type = 4)
    @DeleteMapping("/visitor/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        visitorService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "根据访客码查询")
    @GetMapping("/visitor/by-code/{code}")
    public Result<Visitor> byCode(@PathVariable String code) {
        return Result.success(visitorService.getByCode(code));
    }
}
