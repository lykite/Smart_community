package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lfc.new_community.entity.Role;
import com.lfc.new_community.form.RoleAddForm;
import com.lfc.new_community.form.RoleListForm;
import com.lfc.new_community.form.RoleUpdateForm;
import com.lfc.new_community.mapper.RoleMapper;
import com.lfc.new_community.service.RoleMenuService;
import com.lfc.new_community.service.RoleService;
import com.lfc.new_community.vo.RoleVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    @Autowired
    private RoleMenuService roleMenuService;

    @Override
    public IPage<RoleVO> pageList(RoleListForm form) {
        LambdaQueryWrapper<Role> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(form.getRoleName())) {
            qw.like(Role::getName, form.getRoleName());
        }
        if (StringUtils.hasText(form.getRoleCode())) {
            qw.like(Role::getCode, form.getRoleCode());
        }
        if (form.getStatus() != null) {
            qw.eq(Role::getStatus, form.getStatus());
        }
        qw.eq(Role::getDeleted, 0);
        qw.orderByAsc(Role::getId);
        Page<Role> page = new Page<>(form.getPageNo(), form.getPageSize());
        IPage<Role> rolePage = this.page(page, qw);
        IPage<RoleVO> voPage = new Page<>(rolePage.getCurrent(), rolePage.getSize(), rolePage.getTotal());
        List<RoleVO> voList = rolePage.getRecords().stream().map(role -> {
            RoleVO vo = new RoleVO();
            BeanUtils.copyProperties(role, vo);
            vo.setMenuIds(roleMenuService.listMenuIdsByRoleId(role.getId()));
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveWithMenu(RoleAddForm form) {
        Role role = new Role();
        BeanUtils.copyProperties(form, role);
        role.setDeleted(0);
        boolean saved = this.save(role);
        if (saved && form.getMenuIds() != null && !form.getMenuIds().isEmpty()) {
            roleMenuService.saveOrUpdateMenusByRoleId(role.getId(), form.getMenuIds());
        }
        return saved;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateWithMenu(RoleUpdateForm form) {
        Role role = this.getById(form.getId());
        if (role == null) {
            throw new IllegalArgumentException("角色不存在");
        }
        BeanUtils.copyProperties(form, role);
        boolean updated = this.updateById(role);
        if (updated) {
            roleMenuService.saveOrUpdateMenusByRoleId(role.getId(), form.getMenuIds());
        }
        return updated;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeWithRelation(Long id) {
        roleMenuService.removeByRoleId(id);
        Role role = new Role();
        role.setId(id);
        role.setDeleted(1);
        return this.updateById(role);
    }

    @Override
    public List<Role> listAllOptions() {
        LambdaQueryWrapper<Role> qw = new LambdaQueryWrapper<>();
        qw.eq(Role::getStatus, 1);
        qw.eq(Role::getDeleted, 0);
        qw.orderByAsc(Role::getId);
        return this.list(qw);
    }

    @Override
    public RoleVO getDetail(Long id) {
        Role role = this.getById(id);
        if (role == null) {
            return null;
        }
        RoleVO vo = new RoleVO();
        BeanUtils.copyProperties(role, vo);
        vo.setMenuIds(roleMenuService.listMenuIdsByRoleId(id));
        return vo;
    }
}
