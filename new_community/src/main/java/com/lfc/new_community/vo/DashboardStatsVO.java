package com.lfc.new_community.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DashboardStatsVO {

    private Long totalResidents;

    private Long totalHouses;

    private Long totalDevices;

    private Long todayAccessCount;

    private Long pendingRepair;

    private Long unpaidCount;

    private BigDecimal occupancyRate;

    private BigDecimal deviceOnlineRate;
}
