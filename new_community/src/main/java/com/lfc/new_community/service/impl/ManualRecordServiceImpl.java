package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lfc.new_community.entity.ManualRecord;
import com.lfc.new_community.mapper.ManualRecordMapper;
import com.lfc.new_community.service.ManualRecordService;
import org.springframework.stereotype.Service;

@Service
public class ManualRecordServiceImpl extends ServiceImpl<ManualRecordMapper, ManualRecord> implements ManualRecordService {
}
