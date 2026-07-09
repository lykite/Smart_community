package com.lfc.new_community.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lfc.new_community.entity.UserRole;

import java.util.List;

public interface UserRoleService extends IService<UserRole> {

    boolean saveOrUpdateRolesByUserId(Long userId, List<Long> roleIds);

    List<Long> listRoleIdsByUserId(Long userId);

    boolean removeByUserId(Long userId);
}
