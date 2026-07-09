package com.lfc.new_community.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class DashboardVO {

    private Long personCount;

    private Long houseCount;

    private Long pendingRepairCount;

    private Long overduePaymentCount;

    private BigDecimal unpaidAmount;

    private Long onlineCameraCount;

    private Long todayVisitorCount;

    private Long todayAccessCount;

    private DashboardStatsVO stats;

    private DashboardAccessTrendVO accessTrend;

    private List<ChartVO> ageDistribution;

    private List<ChartVO> repairTypeStats;

    private List<ChartVO> buildingOccupancy;
}
