package com.lfc.new_community.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lfc.new_community.entity.User;
import com.lfc.new_community.form.ResetPasswordForm;
import com.lfc.new_community.form.SwitchStatusForm;
import com.lfc.new_community.form.UserAddForm;
import com.lfc.new_community.form.UserListForm;
import com.lfc.new_community.form.UserUpdateForm;
import com.lfc.new_community.vo.UserInfoVO;
import com.lfc.new_community.vo.UserVO;

public interface UserService extends IService<User> {

    IPage<UserVO> pageList(UserListForm form);

    boolean saveWithRole(UserAddForm form);

    boolean updateWithRole(UserUpdateForm form);

    boolean switchStatus(SwitchStatusForm form);

    boolean resetPassword(ResetPasswordForm form);

    UserVO getDetail(Long id);

    User login(String username, String rawPassword);

    UserInfoVO getUserInfo(Long userId);

    boolean logout(Long userId, String token);
}
