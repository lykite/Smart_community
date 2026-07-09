package com.lfc.new_community.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lfc.new_community.entity.House;
import com.lfc.new_community.form.HouseListForm;
import com.lfc.new_community.vo.HouseVO;

public interface HouseService extends IService<House> {

    IPage<HouseVO> pageList(HouseListForm form);
}
