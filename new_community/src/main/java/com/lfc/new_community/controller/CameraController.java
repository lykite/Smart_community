package com.lfc.new_community.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lfc.new_community.annotation.LogAnnotation;
import com.lfc.new_community.util.Result;
import com.lfc.new_community.entity.Camera;
import com.lfc.new_community.form.CameraListForm;
import com.lfc.new_community.service.CameraService;
import com.lfc.new_community.vo.CameraVO;
import com.lfc.new_community.vo.PageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "门禁-设备管理")
@RestController
@RequestMapping
public class CameraController {

    @Autowired
    private CameraService cameraService;

    @Operation(summary = "设备列表查询")
    @GetMapping("/camera/list")
    public Result<PageVO<CameraVO>> list(@ModelAttribute CameraListForm form) {
        IPage<CameraVO> page = cameraService.pageList(form);
        PageVO<CameraVO> pageVO = new PageVO<>();
        pageVO.setList(page.getRecords());
        pageVO.setTotal(page.getTotal());
        return Result.success(pageVO);
    }

    @Operation(summary = "设备详情")
    @GetMapping("/camera/{id}")
    public Result<Camera> detail(@PathVariable Long id) {
        return Result.success(cameraService.getById(id));
    }

    @Operation(summary = "新增设备")
    @LogAnnotation(value = "新增设备", type = 2)
    @PostMapping("/camera/add")
    public Result<Void> add(@RequestBody Camera camera) {
        cameraService.save(camera);
        return Result.success();
    }

    @Operation(summary = "编辑设备")
    @LogAnnotation(value = "编辑设备", type = 3)
    @PutMapping("/camera/update")
    public Result<Void> update(@RequestBody Camera camera) {
        cameraService.updateById(camera);
        return Result.success();
    }

    @Operation(summary = "删除设备")
    @LogAnnotation(value = "删除设备", type = 4)
    @DeleteMapping("/camera/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        cameraService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "设备状态切换")
    @LogAnnotation(value = "设备状态切换", type = 3)
    @PutMapping("/camera/switch-status")
    public Result<Void> switchStatus(@RequestParam Integer status, @RequestParam Long id) {
        cameraService.switchStatus(id, status);
        return Result.success();
    }
}
