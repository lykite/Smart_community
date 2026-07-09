package com.lfc.new_community.service;

import com.lfc.new_community.vo.DashboardVO;
import com.lfc.new_community.vo.InOutRecordVO;
import com.lfc.new_community.vo.RepairVO;

import java.util.List;

public interface DashboardService {

    DashboardVO getStatistics();

    List<InOutRecordVO> latestAccessRecords(int limit);

    List<RepairVO> pendingRepairs(int limit);
}
