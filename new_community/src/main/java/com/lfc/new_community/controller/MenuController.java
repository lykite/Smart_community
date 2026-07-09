package com.lfc.new_community.controller;

import com.lfc.new_community.util.Result;
import com.lfc.new_community.entity.Menu;
import com.lfc.new_community.form.MenuTreeForm;
import com.lfc.new_community.service.MenuService;
import com.lfc.new_community.vo.MenuRouterVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "系统-菜单管理")
@RestController
@RequestMapping
public class MenuController {

    @Autowired
    private MenuService menuService;

    @Operation(summary = "菜单树形列表")
    @GetMapping("/menu/tree")
    public Result<List<Menu>> tree(@ModelAttribute MenuTreeForm form) {
        return Result.success(menuService.treeList(form));
    }

    @Operation(summary = "菜单详情")
    @GetMapping("/menu/{id}")
    public Result<Menu> detail(@PathVariable Long id) {
        return Result.success(menuService.getById(id));
    }

    @Operation(summary = "新增菜单")
    @PostMapping("/menu/add")
    public Result<Void> add(@RequestBody Menu menu) {
        menuService.checkAndSave(menu);
        return Result.success();
    }

    @Operation(summary = "编辑菜单")
    @PutMapping("/menu/update")
    public Result<Void> update(@RequestBody Menu menu) {
        menuService.checkAndUpdate(menu);
        return Result.success();
    }

    @Operation(summary = "删除菜单")
    @DeleteMapping("/menu/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        menuService.checkAndRemove(id);
        return Result.success();
    }

    @Operation(summary = "构建前端路由")
    @GetMapping("/menu/routers")
    public Result<List<MenuRouterVO>> routers(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(menuService.buildRouters(userId));
    }
}
