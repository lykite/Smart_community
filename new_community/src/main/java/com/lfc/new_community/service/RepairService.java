package com.lfc.new_community.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lfc.new_community.entity.Repair;
import com.lfc.new_community.form.RepairAddForm;
import com.lfc.new_community.form.RepairAssignForm;
import com.lfc.new_community.form.RepairFinishForm;
import com.lfc.new_community.form.RepairListForm;
import com.lfc.new_community.vo.RepairVO;

public interface RepairService extends IService<Repair> {

    IPage<RepairVO> pageList(RepairListForm form);

    boolean assign(RepairAssignForm form);

    boolean finish(RepairFinishForm form);

    boolean createWithImages(RepairAddForm form);
}
