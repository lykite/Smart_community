package com.lfc.new_community.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lfc.new_community.entity.RoleMenu;

import java.util.List;

public interface RoleMenuService extends IService<RoleMenu> {

    boolean saveOrUpdateMenusByRoleId(Long roleId, List<Long> menuIds);

    List<Long> listMenuIdsByRoleId(Long roleId);

    List<Long> listMenuIdsByUserId(Long userId);

    boolean removeByRoleId(Long roleId);
}
