package com.lfc.new_community.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lfc.new_community.entity.InOutRecord;
import com.lfc.new_community.form.InOutListForm;
import com.lfc.new_community.vo.InOutRecordVO;

import java.util.List;

public interface InOutRecordService extends IService<InOutRecord> {

    IPage<InOutRecordVO> pageList(InOutListForm form);

    List<InOutRecordVO> latestRecords(int limit);
}
