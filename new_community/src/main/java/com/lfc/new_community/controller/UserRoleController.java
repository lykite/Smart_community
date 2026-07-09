package com.lfc.new_community.controller;

import com.lfc.new_community.util.Result;
import com.lfc.new_community.service.UserRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "系统-用户角色管理")
@RestController
@RequestMapping
public class UserRoleController {

    @Autowired
    private UserRoleService userRoleService;

    @Operation(summary = "查询用户角色ID列表")
    @GetMapping("/user-role/role-ids/{userId}")
    public Result<List<Long>> roleIds(@PathVariable Long userId) {
        return Result.success(userRoleService.listRoleIdsByUserId(userId));
    }
}
