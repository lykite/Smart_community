package com.lfc.new_community.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lfc.new_community.entity.Role;
import com.lfc.new_community.form.RoleAddForm;
import com.lfc.new_community.form.RoleListForm;
import com.lfc.new_community.form.RoleUpdateForm;
import com.lfc.new_community.vo.RoleVO;

import java.util.List;

public interface RoleService extends IService<Role> {

    IPage<RoleVO> pageList(RoleListForm form);

    boolean saveWithMenu(RoleAddForm form);

    boolean updateWithMenu(RoleUpdateForm form);

    boolean removeWithRelation(Long id);

    List<Role> listAllOptions();

    RoleVO getDetail(Long id);
}
