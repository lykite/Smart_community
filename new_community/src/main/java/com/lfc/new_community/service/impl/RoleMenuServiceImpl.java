package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lfc.new_community.entity.RoleMenu;
import com.lfc.new_community.entity.UserRole;
import com.lfc.new_community.mapper.RoleMenuMapper;
import com.lfc.new_community.mapper.UserRoleMapper;
import com.lfc.new_community.service.RoleMenuService;
import com.lfc.new_community.service.UserRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoleMenuServiceImpl extends ServiceImpl<RoleMenuMapper, RoleMenu> implements RoleMenuService {

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrUpdateMenusByRoleId(Long roleId, List<Long> menuIds) {
        LambdaQueryWrapper<RoleMenu> qw = new LambdaQueryWrapper<>();
        qw.eq(RoleMenu::getRoleId, roleId);
        this.remove(qw);
        if (menuIds != null && !menuIds.isEmpty()) {
            List<RoleMenu> list = new ArrayList<>();
            for (Long menuId : menuIds) {
                RoleMenu rm = new RoleMenu();
                rm.setRoleId(roleId);
                rm.setMenuId(menuId);
                list.add(rm);
            }
            return this.saveBatch(list);
        }
        return true;
    }

    @Override
    public List<Long> listMenuIdsByRoleId(Long roleId) {
        LambdaQueryWrapper<RoleMenu> qw = new LambdaQueryWrapper<>();
        qw.eq(RoleMenu::getRoleId, roleId);
        return this.list(qw).stream().map(RoleMenu::getMenuId).collect(Collectors.toList());
    }

    @Override
    public List<Long> listMenuIdsByUserId(Long userId) {
        LambdaQueryWrapper<UserRole> urQw = new LambdaQueryWrapper<>();
        urQw.eq(UserRole::getUserId, userId);
        List<Long> roleIds = userRoleMapper.selectList(urQw).stream().map(UserRole::getRoleId).collect(Collectors.toList());
        if (roleIds.isEmpty()) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<RoleMenu> rmQw = new LambdaQueryWrapper<>();
        rmQw.in(RoleMenu::getRoleId, roleIds);
        return this.list(rmQw).stream().map(RoleMenu::getMenuId).distinct().collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeByRoleId(Long roleId) {
        LambdaQueryWrapper<RoleMenu> qw = new LambdaQueryWrapper<>();
        qw.eq(RoleMenu::getRoleId, roleId);
        return this.remove(qw);
    }
}
