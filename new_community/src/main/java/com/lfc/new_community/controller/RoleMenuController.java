package com.lfc.new_community.controller;

import com.lfc.new_community.util.Result;
import com.lfc.new_community.service.RoleMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "系统-角色菜单管理")
@RestController
@RequestMapping
public class RoleMenuController {

    @Autowired
    private RoleMenuService roleMenuService;

    @Operation(summary = "查询角色菜单ID列表")
    @GetMapping("/role-menu/menu-ids/{roleId}")
    public Result<List<Long>> menuIds(@PathVariable Long roleId) {
        return Result.success(roleMenuService.listMenuIdsByRoleId(roleId));
    }
}
