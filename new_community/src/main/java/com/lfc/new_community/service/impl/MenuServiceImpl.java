package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lfc.new_community.entity.Menu;
import com.lfc.new_community.entity.Role;
import com.lfc.new_community.entity.User;
import com.lfc.new_community.entity.UserRole;
import com.lfc.new_community.form.MenuTreeForm;
import com.lfc.new_community.mapper.MenuMapper;
import com.lfc.new_community.mapper.UserMapper;
import com.lfc.new_community.mapper.UserRoleMapper;
import com.lfc.new_community.service.MenuService;
import com.lfc.new_community.service.RoleMenuService;
import com.lfc.new_community.service.RoleService;
import com.lfc.new_community.vo.ChildMenuRouterVO;
import com.lfc.new_community.vo.MenuRouterVO;
import com.lfc.new_community.vo.MetaVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {

    @Autowired
    private RoleMenuService roleMenuService;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private RoleService roleService;

    @Autowired
    private UserMapper userMapper;

    private static final Set<Long> DASHBOARD_ID = Collections.singleton(1L);

    private static final Set<Long> PROPERTY_MENU_IDS = new HashSet<>(Arrays.asList(
            1L, 7L, 8L, 9L, 10L, 11L, 47L,
            26L, 27L, 28L, 29L, 30L, 31L, 32L, 33L, 34L, 35L, 36L, 37L
    ));
    private static final Set<Long> SECURITY_MENU_IDS = new HashSet<>(Arrays.asList(
            1L, 12L, 13L, 14L, 15L, 16L,
            38L, 39L, 40L, 41L, 42L, 43L, 44L, 45L, 46L
    ));
    private static final Set<Long> FINANCE_MENU_IDS = new HashSet<>(Arrays.asList(
            1L, 7L, 9L, 10L, 32L, 33L, 34L
    ));
    private static final Set<Long> USER_MENU_IDS = DASHBOARD_ID;

    private Set<Long> codeToDefaultMenuIds(String code) {
        if (code == null) return USER_MENU_IDS;
        switch (code) {
            case "ROLE_ADMIN": return null; // null 表示超管，给全部菜单
            case "ROLE_PROPERTY": return PROPERTY_MENU_IDS;
            case "ROLE_SECURITY": return SECURITY_MENU_IDS;
            case "ROLE_FINANCE": return FINANCE_MENU_IDS;
            case "ROLE_USER":
            default: return USER_MENU_IDS;
        }
    }

    private Set<Long> fallbackByUserInfo(Long userId) {
        try {
            User user = userMapper.selectById(userId);
            if (user == null) return Collections.emptySet();
            String uname = StringUtils.hasText(user.getUsername()) ? user.getUsername().toLowerCase() : "";
            String nick  = StringUtils.hasText(user.getNickname()) ? user.getNickname() : "";
            String name  = StringUtils.hasText(user.getName()) ? user.getName() : "";
            String combined = uname + "|" + nick + "|" + name;
            if ("admin".equals(uname) || (userId != null && userId == 1L)) return null; // 超管
            if (combined.contains("wuye") || combined.contains("物业") || combined.contains("property")) {
                log.warn("用户 userId={} 无 sys_user_role 绑定，按 username/nickname 关键词兜底为物业管理员菜单", userId);
                return PROPERTY_MENU_IDS;
            }
            if (combined.contains("baoan") || combined.contains("保安") || combined.contains("security")) {
                log.warn("用户 userId={} 无 sys_user_role 绑定，按 username/nickname 关键词兜底为保安菜单", userId);
                return SECURITY_MENU_IDS;
            }
            if (combined.contains("caiwu") || combined.contains("财务") || combined.contains("finance")) {
                log.warn("用户 userId={} 无 sys_user_role 绑定，按 username/nickname 关键词兜底为财务菜单", userId);
                return FINANCE_MENU_IDS;
            }
            if (combined.contains("zhuhu") || combined.contains("住户") || combined.contains("user") || combined.contains("业主")) {
                log.warn("用户 userId={} 无 sys_user_role 绑定，按 username/nickname 关键词兜底为普通用户菜单", userId);
                return USER_MENU_IDS;
            }
            // 完全无匹配，至少给一个首页
            log.warn("用户 userId={}(username={}) 完全未匹配角色关键词，仅兜底首页菜单", userId, uname);
            return USER_MENU_IDS;
        } catch (Exception e) {
            log.warn("兜底查用户信息失败: userId={}, err={}", userId, e.getMessage());
            return USER_MENU_IDS;
        }
    }

    private Set<Long> fallbackDefaultMenuIdsByUser(Long userId) {
        try {
            LambdaQueryWrapper<UserRole> urQw = new LambdaQueryWrapper<>();
            urQw.eq(UserRole::getUserId, userId);
            List<Long> roleIds = userRoleMapper.selectList(urQw)
                    .stream().map(UserRole::getRoleId).filter(Objects::nonNull).collect(Collectors.toList());
            if (roleIds.isEmpty()) {
                // 连 sys_user_role 都没绑定 → 再走一层按用户信息兜底
                return fallbackByUserInfo(userId);
            }
            LambdaQueryWrapper<Role> rqw = new LambdaQueryWrapper<>();
            rqw.in(Role::getId, roleIds);
            rqw.eq(Role::getStatus, 1);
            List<Role> roles = roleService.list(rqw);
            if (roles == null || roles.isEmpty()) {
                return fallbackByUserInfo(userId);
            }
            Set<Long> merged = new HashSet<>();
            for (Role r : roles) {
                Set<Long> byCode = codeToDefaultMenuIds(r.getCode());
                if (byCode == null) return null; // 任一角色是超管 → 按超管
                merged.addAll(byCode);
            }
            if (merged.isEmpty()) return USER_MENU_IDS;
            return merged;
        } catch (Exception e) {
            log.warn("计算用户默认兜底菜单失败: userId={}, err={}", userId, e.getMessage());
            return USER_MENU_IDS;
        }
    }

    @Override
    public List<Menu> treeList(MenuTreeForm form) {
        LambdaQueryWrapper<Menu> qw = new LambdaQueryWrapper<>();
        qw.eq(Menu::getDeleted, 0);
        if (StringUtils.hasText(form.getMenuName())) {
            qw.like(Menu::getName, form.getMenuName());
        }
        if (form.getStatus() != null) {
            qw.eq(Menu::getStatus, form.getStatus());
        }
        qw.orderByAsc(Menu::getSort);
        List<Menu> allList = this.list(qw);
        return buildTree(allList, 0L);
    }

    private List<Menu> buildTree(List<Menu> allList, Long parentId) {
        List<Menu> result = new ArrayList<>();
        for (Menu menu : allList) {
            if (parentId.equals(menu.getParentId())) {
                menu.setChildren(buildTree(allList, menu.getId()));
                result.add(menu);
            }
        }
        return result;
    }

    @Override
    public List<MenuRouterVO> buildRouters(Long userId) {
        List<Long> menuIds = null;
        try {
            menuIds = roleMenuService.listMenuIdsByUserId(userId);
        } catch (Exception e) {
            log.warn("查询用户菜单ID失败: {}", e.getMessage());
            menuIds = Collections.emptyList();
        }
        if (menuIds == null) menuIds = Collections.emptyList();

        boolean isSuperAdmin = userId != null && userId == 1L;

        // === 关键兜底：当非超管且 sys_role_menu 查不到任何菜单时，按角色 code 匹配默认菜单 ===
        if (!isSuperAdmin && menuIds.isEmpty()) {
            Set<Long> fallback = fallbackDefaultMenuIdsByUser(userId);
            if (fallback == null) {
                isSuperAdmin = true; // fallback 返回 null 表示包含 ROLE_ADMIN → 按超管处理
            } else if (!fallback.isEmpty()) {
                log.info("用户 userId={} 的 sys_role_menu 为空，已按角色默认菜单兜底: menuIds={}", userId, fallback);
                menuIds = new ArrayList<>(fallback);
            } else {
                log.warn("用户 userId={} 的 sys_role_menu 为空且未匹配到默认角色，将返回空菜单", userId);
            }
        }

        List<Long> finalMenuIds = new ArrayList<>();
        if (!isSuperAdmin) {
            LambdaQueryWrapper<Menu> allQw = new LambdaQueryWrapper<>();
            allQw.eq(Menu::getDeleted, 0);
            List<Menu> menusForAncestor = this.list(allQw);
            java.util.Map<Long, Menu> idToMenu = new java.util.HashMap<>();
            for (Menu m : menusForAncestor) {
                idToMenu.put(m.getId(), m);
            }
            java.util.Set<Long> idSet = new java.util.HashSet<>(menuIds);
            for (Long menuId : menuIds) {
                Long cur = menuId;
                int guard = 0;
                while (cur != null && cur > 0 && guard < 100) {
                    idSet.add(cur);
                    Menu m = idToMenu.get(cur);
                    if (m == null || m.getParentId() == null || m.getParentId() == 0L) break;
                    cur = m.getParentId();
                    guard++;
                }
            }
            finalMenuIds.addAll(idSet);
        }

        LambdaQueryWrapper<Menu> qw = new LambdaQueryWrapper<>();
        if (isSuperAdmin) {
            // 超管不加 ID 过滤，但仍要过滤 type/status/deleted
        } else if (finalMenuIds.isEmpty()) {
            log.info("用户 userId={} 最终菜单ID集合为空，返回空路由列表", userId);
            return new ArrayList<>();
        } else {
            qw.in(Menu::getId, finalMenuIds);
        }
        qw.in(Menu::getType, 1, 2);
        qw.eq(Menu::getStatus, 1);
        qw.eq(Menu::getDeleted, 0);
        qw.orderByAsc(Menu::getSort);
        List<Menu> allMenus = this.list(qw);
        if (allMenus == null) allMenus = Collections.emptyList();
        log.info("用户 userId={} 构建路由，命中菜单{}条，是否超管={}", userId, allMenus.size(), isSuperAdmin);
        List<Menu> parentMenus = allMenus.stream()
                .filter(m -> m.getParentId() == 0L)
                .collect(Collectors.toList());
        List<MenuRouterVO> result = new ArrayList<>();
        for (Menu pm : parentMenus) {
            MenuRouterVO vo = new MenuRouterVO();
            vo.setName(pm.getMenuCode());
            vo.setPath(pm.getPath());
            vo.setComponent("Layout");
            vo.setRedirect(pm.getRedirect());
            MetaVO meta = new MetaVO();
            meta.setTitle(pm.getMenuName());
            meta.setIcon(pm.getIcon());
            vo.setMeta(meta);
            List<Menu> children = allMenus.stream()
                    .filter(m -> pm.getId().equals(m.getParentId()))
                    .collect(Collectors.toList());
            if (!children.isEmpty()) {
                List<ChildMenuRouterVO> childList = new ArrayList<>();
                for (Menu cm : children) {
                    ChildMenuRouterVO cvo = new ChildMenuRouterVO();
                    cvo.setName(cm.getMenuCode());
                    cvo.setPath(cm.getPath());
                    String component = cm.getComponent();
                    if (component != null && component.startsWith("/")) {
                        component = component.substring(1);
                    }
                    cvo.setComponent(component);
                    MetaVO cmeta = new MetaVO();
                    cmeta.setTitle(cm.getMenuName());
                    cmeta.setIcon(cm.getIcon());
                    cvo.setMeta(cmeta);
                    childList.add(cvo);
                }
                vo.setChildren(childList);
            }
            result.add(vo);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean checkAndSave(Menu menu) {
        menu.setDeleted(0);
        return this.save(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean checkAndUpdate(Menu menu) {
        return this.updateById(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean checkAndRemove(Long id) {
        LambdaQueryWrapper<Menu> qw = new LambdaQueryWrapper<>();
        qw.eq(Menu::getParentId, id);
        qw.eq(Menu::getDeleted, 0);
        long count = this.count(qw);
        if (count > 0) {
            throw new IllegalArgumentException("存在子菜单，无法删除");
        }
        Menu menu = new Menu();
        menu.setId(id);
        menu.setDeleted(1);
        return this.updateById(menu);
    }
}
