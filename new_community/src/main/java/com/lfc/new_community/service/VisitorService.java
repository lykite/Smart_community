package com.lfc.new_community.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lfc.new_community.entity.Visitor;
import com.lfc.new_community.form.VisitorAddForm;
import com.lfc.new_community.form.VisitorListForm;

public interface VisitorService extends IService<Visitor> {

    IPage<Visitor> pageList(VisitorListForm form);

    Visitor register(VisitorAddForm form);

    boolean leave(Long id);

    Visitor getByCode(String code);
}
