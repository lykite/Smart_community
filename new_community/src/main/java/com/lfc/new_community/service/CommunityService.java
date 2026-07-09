package com.lfc.new_community.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lfc.new_community.entity.Community;

public interface CommunityService extends IService<Community> {

    Community getCurrent();
}
