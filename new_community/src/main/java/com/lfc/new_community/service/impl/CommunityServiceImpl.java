package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lfc.new_community.entity.Community;
import com.lfc.new_community.mapper.CommunityMapper;
import com.lfc.new_community.service.CommunityService;
import org.springframework.stereotype.Service;

@Service
public class CommunityServiceImpl extends ServiceImpl<CommunityMapper, Community> implements CommunityService {

    @Override
    public Community getCurrent() {
        LambdaQueryWrapper<Community> qw = new LambdaQueryWrapper<>();
        qw.last("LIMIT 1");
        return this.getOne(qw);
    }
}
