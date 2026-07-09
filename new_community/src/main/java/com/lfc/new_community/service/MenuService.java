package com.lfc.new_community.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lfc.new_community.entity.Menu;
import com.lfc.new_community.form.MenuTreeForm;
import com.lfc.new_community.vo.MenuRouterVO;

import java.util.List;

public interface MenuService extends IService<Menu> {

    List<Menu> treeList(MenuTreeForm form);

    List<MenuRouterVO> buildRouters(Long userId);

    boolean checkAndSave(Menu menu);

    boolean checkAndUpdate(Menu menu);

    boolean checkAndRemove(Long id);
}
