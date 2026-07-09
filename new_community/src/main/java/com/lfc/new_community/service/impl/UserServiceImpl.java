package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lfc.new_community.entity.Role;
import com.lfc.new_community.entity.User;
import com.lfc.new_community.form.ResetPasswordForm;
import com.lfc.new_community.form.SwitchStatusForm;
import com.lfc.new_community.form.UserAddForm;
import com.lfc.new_community.form.UserListForm;
import com.lfc.new_community.form.UserUpdateForm;
import com.lfc.new_community.mapper.UserMapper;
import com.lfc.new_community.service.RoleService;
import com.lfc.new_community.service.UserRoleService;
import com.lfc.new_community.service.UserService;
import com.lfc.new_community.interceptor.JwtAuthInterceptor;
import com.lfc.new_community.util.JwtUtil;
import com.lfc.new_community.util.TokenBlacklistLocalCache;
import com.lfc.new_community.vo.UserInfoVO;
import com.lfc.new_community.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final PasswordEncoder passwordEncoder;
    private final UserRoleService userRoleService;
    private final RoleService roleService;
    private final StringRedisTemplate stringRedisTemplate;
    private final JwtUtil jwtUtil;
    private final TokenBlacklistLocalCache blacklistLocalCache;

    private static final long DEFAULT_TOKEN_EXPIRE_MS = 24L * 60 * 60 * 1000;

    @Override
    public IPage<UserVO> pageList(UserListForm form) {
        LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(form.getUsername())) {
            qw.like(User::getUsername, form.getUsername());
        }
        if (StringUtils.hasText(form.getNickname())) {
            qw.like(User::getNickname, form.getNickname());
        }
        if (form.getStatus() != null) {
            qw.eq(User::getStatus, form.getStatus());
        }
        qw.eq(User::getDeleted, 0);
        qw.orderByDesc(User::getCreateTime);
        Page<User> page = new Page<>(form.getPageNo(), form.getPageSize());
        IPage<User> userPage = this.page(page, qw);
        IPage<UserVO> voPage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        List<UserVO> voList = userPage.getRecords().stream().map(user -> {
            UserVO vo = new UserVO();
            BeanUtils.copyProperties(user, vo);
            List<Long> roleIds = userRoleService.listRoleIdsByUserId(user.getId());
            vo.setRoleIds(roleIds);
            if (!roleIds.isEmpty()) {
                LambdaQueryWrapper<Role> rqw = new LambdaQueryWrapper<>();
                rqw.in(Role::getId, roleIds);
                List<Role> roleList = roleService.list(rqw);
                vo.setRoles(roleList.stream().map(Role::getRoleCode).collect(Collectors.toList()));
                List<String> roleNames = roleList.stream()
                        .map(Role::getName)
                        .filter(StringUtils::hasText)
                        .collect(Collectors.toList());
                vo.setRoleName(String.join(" / ", roleNames));
                if (!roleNames.isEmpty()) {
                    vo.setRole(roleNames.get(0));
                }
            } else {
                vo.setRoles(new ArrayList<>());
                vo.setRoleName("");
                vo.setRole("");
            }
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveWithRole(UserAddForm form) {
        LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
        qw.eq(User::getUsername, form.getUsername());
        qw.eq(User::getDeleted, 0);
        User exist = this.getOne(qw);
        if (exist != null) {
            throw new IllegalArgumentException("用户名已存在");
        }
        User user = new User();
        BeanUtils.copyProperties(form, user);
        String rawPassword = StringUtils.hasText(form.getPassword()) ? form.getPassword() : "123456";
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setStatus(1);
        user.setDeleted(0);
        boolean saved = this.save(user);
        if (saved && form.getRoleIds() != null && !form.getRoleIds().isEmpty()) {
            userRoleService.saveOrUpdateRolesByUserId(user.getId(), form.getRoleIds());
        }
        return saved;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateWithRole(UserUpdateForm form) {
        User user = this.getById(form.getId());
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        BeanUtils.copyProperties(form, user);
        boolean updated = this.updateById(user);
        if (updated) {
            userRoleService.saveOrUpdateRolesByUserId(user.getId(), form.getRoleIds());
        }
        return updated;
    }

    @Override
    public boolean switchStatus(SwitchStatusForm form) {
        if (form.getId() == 1L && form.getStatus() == 0) {
            throw new IllegalArgumentException("不允许禁用超级管理员");
        }
        User user = new User();
        user.setId(form.getId());
        user.setStatus(form.getStatus());
        return this.updateById(user);
    }

    @Override
    public boolean resetPassword(ResetPasswordForm form) {
        String newPassword = StringUtils.hasText(form.getNewPassword()) ? form.getNewPassword() : "123456";
        User user = new User();
        user.setId(form.getId());
        user.setPassword(passwordEncoder.encode(newPassword));
        return this.updateById(user);
    }

    @Override
    public UserVO getDetail(Long id) {
        User user = this.getById(id);
        if (user == null) {
            return null;
        }
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        List<Long> roleIds = userRoleService.listRoleIdsByUserId(id);
        vo.setRoleIds(roleIds);
        if (!roleIds.isEmpty()) {
            LambdaQueryWrapper<Role> rqw = new LambdaQueryWrapper<>();
            rqw.in(Role::getId, roleIds);
            List<Role> roleList = roleService.list(rqw);
            vo.setRoles(roleList.stream().map(Role::getRoleCode).collect(Collectors.toList()));
            List<String> roleNames = roleList.stream()
                    .map(Role::getName)
                    .filter(StringUtils::hasText)
                    .collect(Collectors.toList());
            vo.setRoleName(String.join(" / ", roleNames));
            if (!roleNames.isEmpty()) {
                vo.setRole(roleNames.get(0));
            }
        } else {
            vo.setRoles(new ArrayList<>());
            vo.setRoleName("");
            vo.setRole("");
        }
        return vo;
    }

    @Override
    public User login(String username, String rawPassword) {
        LambdaQueryWrapper<User> qw = new LambdaQueryWrapper<>();
        qw.eq(User::getUsername, username);
        qw.eq(User::getDeleted, 0);
        User user = this.getOne(qw);
        if (user == null) {
            throw new IllegalArgumentException("账号不存在");
        }
        if (user.getStatus() == 0) {
            throw new IllegalArgumentException("账号已禁用");
        }
        boolean passwordOk = false;
        try {
            passwordOk = passwordEncoder.matches(rawPassword, user.getPassword());
        } catch (Exception e) {
            passwordOk = false;
        }
        if (!passwordOk && rawPassword != null && rawPassword.equals(user.getPassword())) {
            User update = new User();
            update.setId(user.getId());
            update.setPassword(passwordEncoder.encode(rawPassword));
            this.updateById(update);
            user.setPassword(update.getPassword());
            passwordOk = true;
        }
        if (!passwordOk) {
            throw new IllegalArgumentException("密码错误");
        }
        return user;
    }

    @Override
    public UserInfoVO getUserInfo(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            return null;
        }
        UserInfoVO vo = new UserInfoVO();
        BeanUtils.copyProperties(user, vo);
        vo.setUserId(user.getId());
        List<Long> roleIds = userRoleService.listRoleIdsByUserId(userId);
        if (!roleIds.isEmpty()) {
            LambdaQueryWrapper<Role> rqw = new LambdaQueryWrapper<>();
            rqw.in(Role::getId, roleIds);
            List<Role> roles = roleService.list(rqw);
            vo.setRoles(roles.stream().map(Role::getRoleCode).collect(Collectors.toList()));
        }
        return vo;
    }

    @Override
    public boolean logout(Long userId, String token) {
        if (!StringUtils.hasText(token)) return true;
        long expire = DEFAULT_TOKEN_EXPIRE_MS;
        try {
            Long expireFromJwt = jwtUtil.getExpireAtFromToken(token);
            if (expireFromJwt != null && expireFromJwt > 0) {
                expire = expireFromJwt;
            }
        } catch (Exception ignored) {}
        String blacklistKey = "token-blacklist:" + JwtAuthInterceptor.sha256(token);
        try {
            stringRedisTemplate.opsForValue().set(blacklistKey, "1", expire, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            log.warn("Redis 不可用，token 黑名单存入本地缓存: {}", e.getMessage());
            blacklistLocalCache.add(blacklistKey, expire);
        }
        return true;
    }
}
