package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lfc.new_community.entity.House;
import com.lfc.new_community.form.HouseListForm;
import com.lfc.new_community.mapper.HouseMapper;
import com.lfc.new_community.service.HouseService;
import com.lfc.new_community.vo.HouseVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class HouseServiceImpl extends ServiceImpl<HouseMapper, House> implements HouseService {

    @Override
    public IPage<HouseVO> pageList(HouseListForm form) {
        LambdaQueryWrapper<House> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(form.getBuilding())) {
            qw.like(House::getBuilding, form.getBuilding());
        }
        if (StringUtils.hasText(form.getUnit())) {
            qw.like(House::getUnit, form.getUnit());
        }
        if (StringUtils.hasText(form.getRoomNo())) {
            qw.like(House::getRoom, form.getRoomNo());
        }
        if (form.getStatus() != null) {
            qw.eq(House::getStatus, form.getStatus());
        }
        qw.eq(House::getDeleted, 0);
        qw.orderByAsc(House::getBuilding).orderByAsc(House::getUnit).orderByAsc(House::getRoom);
        Page<House> page = new Page<>(form.getPageNo(), form.getPageSize());
        IPage<House> housePage = this.page(page, qw);
        IPage<HouseVO> voPage = new Page<>(housePage.getCurrent(), housePage.getSize(), housePage.getTotal());
        List<HouseVO> voList = housePage.getRecords().stream().map(house -> {
            HouseVO vo = new HouseVO();
            BeanUtils.copyProperties(house, vo);
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }
}
