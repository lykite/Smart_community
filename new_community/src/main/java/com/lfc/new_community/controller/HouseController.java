package com.lfc.new_community.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lfc.new_community.annotation.LogAnnotation;
import com.lfc.new_community.util.Result;
import com.lfc.new_community.entity.House;
import com.lfc.new_community.form.HouseListForm;
import com.lfc.new_community.service.HouseService;
import com.lfc.new_community.vo.HouseVO;
import com.lfc.new_community.vo.PageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "物业管理-房屋管理")
@RestController
@RequestMapping
public class HouseController {

    @Autowired
    private HouseService houseService;

    @Operation(summary = "房屋列表查询")
    @GetMapping("/house/list")
    public Result<PageVO<HouseVO>> list(@ModelAttribute HouseListForm form) {
        IPage<HouseVO> page = houseService.pageList(form);
        PageVO<HouseVO> pageVO = new PageVO<>();
        pageVO.setList(page.getRecords());
        pageVO.setTotal(page.getTotal());
        return Result.success(pageVO);
    }

    @Operation(summary = "房屋详情")
    @GetMapping("/house/{id}")
    public Result<House> detail(@PathVariable Long id) {
        return Result.success(houseService.getById(id));
    }

    @Operation(summary = "新增房屋")
    @LogAnnotation(value = "新增房屋", type = 2)
    @PostMapping("/house/add")
    public Result<Void> add(@RequestBody House house) {
        houseService.save(house);
        return Result.success();
    }

    @Operation(summary = "编辑房屋")
    @LogAnnotation(value = "编辑房屋", type = 3)
    @PutMapping("/house/update")
    public Result<Void> update(@RequestBody House house) {
        houseService.updateById(house);
        return Result.success();
    }

    @Operation(summary = "删除房屋")
    @LogAnnotation(value = "删除房屋", type = 4)
    @DeleteMapping("/house/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        houseService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "房屋选项列表")
    @GetMapping("/house/options")
    public Result<List<House>> options() {
        return Result.success(houseService.list());
    }
}
