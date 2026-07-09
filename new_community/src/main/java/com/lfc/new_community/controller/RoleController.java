package com.lfc.new_community.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lfc.new_community.annotation.LogAnnotation;
import com.lfc.new_community.util.Result;
import com.lfc.new_community.entity.Role;
import com.lfc.new_community.form.RoleAddForm;
import com.lfc.new_community.form.RoleListForm;
import com.lfc.new_community.form.RoleMenuSaveForm;
import com.lfc.new_community.form.RoleUpdateForm;
import com.lfc.new_community.service.RoleMenuService;
import com.lfc.new_community.service.RoleService;
import com.lfc.new_community.vo.PageVO;
import com.lfc.new_community.vo.RoleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Tag(name = "系统-角色管理")
@RestController
@RequestMapping
public class RoleController {

    @Autowired
    private RoleService roleService;

    @Autowired
    private RoleMenuService roleMenuService;

    private static final Long SUPER_ADMIN_ID = 1L;

    private boolean isSuperAdmin(HttpServletRequest request) {
        Object userIdObj = request.getAttribute("userId");
        if (userIdObj instanceof Long) {
            return SUPER_ADMIN_ID.equals(userIdObj);
        }
        return false;
    }

    private void requireSuperAdmin(HttpServletRequest request) {
        if (!isSuperAdmin(request)) {
            throw new SecurityException("权限不足，仅超级管理员可配置角色权限");
        }
    }

    @Operation(summary = "角色列表查询")
    @GetMapping("/role/list")
    public Result<PageVO<RoleVO>> list(@ModelAttribute RoleListForm form) {
        IPage<RoleVO> page = roleService.pageList(form);
        PageVO<RoleVO> pageVO = new PageVO<>();
        pageVO.setList(page.getRecords());
        pageVO.setTotal(page.getTotal());
        return Result.success(pageVO);
    }

    @Operation(summary = "角色详情")
    @GetMapping("/role/{id}")
    public Result<RoleVO> detail(@PathVariable Long id) {
        return Result.success(roleService.getDetail(id));
    }

    @Operation(summary = "新增角色")
    @LogAnnotation("新增角色")
    @PostMapping("/role/add")
    public Result<Void> add(@RequestBody @Valid RoleAddForm form) {
        roleService.saveWithMenu(form);
        return Result.success();
    }

    @Operation(summary = "编辑角色")
    @LogAnnotation("编辑角色")
    @PutMapping("/role/update")
    public Result<Void> update(@RequestBody @Valid RoleUpdateForm form) {
        roleService.updateWithMenu(form);
        return Result.success();
    }

    @Operation(summary = "删除角色")
    @LogAnnotation("删除角色")
    @DeleteMapping("/role/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.removeWithRelation(id);
        return Result.success();
    }

    @Operation(summary = "角色选项列表")
    @GetMapping("/role/options")
    public Result<List<Role>> options() {
        return Result.success(roleService.listAllOptions());
    }

    @Operation(summary = "查询角色已分配的菜单ID列表（权限配置回填）")
    @GetMapping("/role/menu/{roleId}")
    public Result<List<Long>> listMenusByRole(@PathVariable Long roleId, HttpServletRequest request) {
        requireSuperAdmin(request);
        List<Long> list = roleMenuService.listMenuIdsByRoleId(roleId);
        return Result.success(list == null ? new ArrayList<>() : list);
    }

    @Operation(summary = "保存角色菜单权限配置（仅超级管理员可用）")
    @LogAnnotation("保存角色权限配置")
    @PostMapping("/role/menu/save")
    public Result<Void> saveRoleMenus(@RequestBody @Valid RoleMenuSaveForm form, HttpServletRequest request) {
        requireSuperAdmin(request);
        roleMenuService.saveOrUpdateMenusByRoleId(form.getRoleId(), form.getMenuIds());
        return Result.success();
    }
}
