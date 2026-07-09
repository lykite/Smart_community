package com.lfc.new_community.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lfc.new_community.annotation.LogAnnotation;
import com.lfc.new_community.util.Result;
import com.lfc.new_community.form.*;
import com.lfc.new_community.service.UserService;
import com.lfc.new_community.vo.PageVO;
import com.lfc.new_community.vo.UserInfoVO;
import com.lfc.new_community.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Tag(name = "系统-用户管理")
@RestController
@RequestMapping
public class UserController {

    @Autowired
    private UserService userService;

    @Operation(summary = "用户列表查询")
    @LogAnnotation(value = "用户列表查询", type = 5)
    @GetMapping("/user/list")
    public Result<PageVO<UserVO>> list(@ModelAttribute UserListForm form) {
        IPage<UserVO> page = userService.pageList(form);
        PageVO<UserVO> pageVO = new PageVO<>();
        pageVO.setList(page.getRecords());
        pageVO.setTotal(page.getTotal());
        return Result.success(pageVO);
    }

    @Operation(summary = "用户详情")
    @GetMapping("/user/{id}")
    public Result<UserVO> detail(@PathVariable Long id) {
        return Result.success(userService.getDetail(id));
    }

    @Operation(summary = "新增用户")
    @LogAnnotation(value = "新增用户", type = 2)
    @PostMapping("/user/add")
    public Result<Void> add(@RequestBody @Valid UserAddForm form) {
        userService.saveWithRole(form);
        return Result.success();
    }

    @Operation(summary = "编辑用户")
    @LogAnnotation(value = "编辑用户", type = 3)
    @PutMapping("/user/update")
    public Result<Void> update(@RequestBody @Valid UserUpdateForm form) {
        userService.updateWithRole(form);
        return Result.success();
    }

    @Operation(summary = "删除用户")
    @LogAnnotation(value = "删除用户", type = 4)
    @DeleteMapping("/user/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "用户状态切换")
    @LogAnnotation(value = "用户状态切换", type = 3)
    @PutMapping("/user/switch-status")
    public Result<Void> switchStatus(@RequestBody @Valid SwitchStatusForm form) {
        userService.switchStatus(form);
        return Result.success();
    }

    @Operation(summary = "重置用户密码")
    @LogAnnotation(value = "重置用户密码", type = 3)
    @PutMapping("/user/reset-password")
    public Result<Void> resetPassword(@RequestBody @Valid ResetPasswordForm form) {
        userService.resetPassword(form);
        return Result.success();
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/user/info")
    public Result<UserInfoVO> info(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.getUserInfo(userId));
    }
}
