package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lfc.new_community.entity.Camera;
import com.lfc.new_community.entity.House;
import com.lfc.new_community.entity.InOutRecord;
import com.lfc.new_community.entity.Payment;
import com.lfc.new_community.entity.Person;
import com.lfc.new_community.entity.Repair;
import com.lfc.new_community.entity.Visitor;
import com.lfc.new_community.mapper.CameraMapper;
import com.lfc.new_community.mapper.HouseMapper;
import com.lfc.new_community.mapper.InOutRecordMapper;
import com.lfc.new_community.mapper.PaymentMapper;
import com.lfc.new_community.mapper.PersonMapper;
import com.lfc.new_community.mapper.RepairMapper;
import com.lfc.new_community.mapper.VisitorMapper;
import com.lfc.new_community.service.DashboardService;
import com.lfc.new_community.service.InOutRecordService;
import com.lfc.new_community.service.RepairService;
import com.lfc.new_community.vo.ChartVO;
import com.lfc.new_community.vo.DashboardAccessTrendVO;
import com.lfc.new_community.vo.DashboardStatsVO;
import com.lfc.new_community.vo.DashboardVO;
import com.lfc.new_community.vo.InOutRecordVO;
import com.lfc.new_community.vo.RepairVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.util.StringUtils;

@Slf4j
@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private PersonMapper personMapper;

    @Autowired
    private HouseMapper houseMapper;

    @Autowired
    private RepairMapper repairMapper;

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private CameraMapper cameraMapper;

    @Autowired
    private VisitorMapper visitorMapper;

    @Autowired
    private InOutRecordMapper inOutRecordMapper;

    @Autowired
    private InOutRecordService inOutRecordService;

    @Autowired
    private RepairService repairService;

    private static long toLong(Number n) {
        return n == null ? 0L : n.longValue();
    }

    @Override
    public DashboardVO getStatistics() {
        DashboardVO vo = new DashboardVO();
        try {
            LambdaQueryWrapper<Person> personQw = new LambdaQueryWrapper<>();
            personQw.eq(Person::getDeleted, 0);
            List<Person> allPersonList = personMapper.selectList(personQw);
            vo.setPersonCount(toLong(allPersonList == null ? 0 : allPersonList.size()));

            LambdaQueryWrapper<House> houseQw = new LambdaQueryWrapper<>();
            houseQw.eq(House::getDeleted, 0);
            List<House> allHouseList = houseMapper.selectList(houseQw);
            vo.setHouseCount(toLong(allHouseList == null ? 0 : allHouseList.size()));

            LambdaQueryWrapper<Repair> pendingRepairQw = new LambdaQueryWrapper<>();
            pendingRepairQw.in(Repair::getStatus, "待处理", "处理中");
            List<Repair> pendingRepairList = repairMapper.selectList(pendingRepairQw);
            vo.setPendingRepairCount(toLong(pendingRepairList == null ? 0 : pendingRepairList.size()));

            LambdaQueryWrapper<Payment> overdueQw = new LambdaQueryWrapper<>();
            overdueQw.eq(Payment::getStatus, "逾期");
            vo.setOverduePaymentCount(toLong(paymentMapper.selectCount(overdueQw)));

            LambdaQueryWrapper<Payment> unpaidQw = new LambdaQueryWrapper<>();
            unpaidQw.eq(Payment::getStatus, "未缴费");
            List<Payment> unpaidList = paymentMapper.selectList(unpaidQw);
            BigDecimal unpaidAmount = BigDecimal.ZERO;
            long unpaidCount = 0;
            if (unpaidList != null) {
                unpaidCount = unpaidList.size();
                for (Payment p : unpaidList) {
                    if (p != null && p.getAmount() != null) {
                        unpaidAmount = unpaidAmount.add(p.getAmount());
                    }
                }
            }
            vo.setUnpaidAmount(unpaidAmount);

            LambdaQueryWrapper<Camera> cameraQw = new LambdaQueryWrapper<>();
            cameraQw.eq(Camera::getDeleted, 0);
            List<Camera> allCameraList = cameraMapper.selectList(cameraQw);
            long onlineCamera = 0;
            long totalCamera = 0;
            if (allCameraList != null) {
                totalCamera = allCameraList.size();
                for (Camera c : allCameraList) {
                    if (c != null && c.getStatus() != null && c.getStatus() == 1) onlineCamera++;
                }
            }
            vo.setOnlineCameraCount(onlineCamera);

            LocalDate today = LocalDate.now();
            LocalDateTime startOfDay = today.atStartOfDay();
            LocalDateTime endOfDay = today.atTime(23, 59, 59);

            LambdaQueryWrapper<Visitor> todayVisitorQw = new LambdaQueryWrapper<>();
            todayVisitorQw.ge(Visitor::getVisitTime, startOfDay);
            todayVisitorQw.le(Visitor::getVisitTime, endOfDay);
            vo.setTodayVisitorCount(toLong(visitorMapper.selectCount(todayVisitorQw)));

            LambdaQueryWrapper<InOutRecord> todayAccessQw = new LambdaQueryWrapper<>();
            todayAccessQw.ge(InOutRecord::getPassTime, startOfDay);
            todayAccessQw.le(InOutRecord::getPassTime, endOfDay);
            long todayAccessCount = toLong(inOutRecordMapper.selectCount(todayAccessQw));
            vo.setTodayAccessCount(todayAccessCount);

            // ============================================================
            // 补 1：DashboardStatsVO（统计总览，兼容前端 initStatList 旧字段）
            // ============================================================
            DashboardStatsVO statsVO = new DashboardStatsVO();
            statsVO.setTotalResidents(vo.getPersonCount());
            statsVO.setTotalHouses(vo.getHouseCount());
            statsVO.setTotalDevices(totalCamera);
            statsVO.setTodayAccessCount(todayAccessCount);
            statsVO.setPendingRepair(vo.getPendingRepairCount());
            statsVO.setUnpaidCount(unpaidCount);
            long occupiedHouses = 0;
            if (allPersonList != null && allHouseList != null) {
                Map<String, Long> roomMap = allHouseList.stream()
                        .filter(h -> h != null)
                        .collect(Collectors.groupingBy(h -> (h.getBuilding() == null ? "" : h.getBuilding())
                                + "|" + (h.getUnit() == null ? "" : h.getUnit())
                                + "|" + (h.getRoom() == null ? "" : h.getRoom()), Collectors.counting()));
                for (Person p : allPersonList) {
                    if (p == null) continue;
                    String key = (p.getBuilding() == null ? "" : p.getBuilding())
                            + "|" + (p.getUnit() == null ? "" : p.getUnit())
                            + "|" + (p.getRoom() == null ? "" : p.getRoom());
                    if (roomMap.containsKey(key)) occupiedHouses++;
                }
            }
            long total = vo.getHouseCount() == null ? 0 : vo.getHouseCount();
            BigDecimal occupancy = total > 0
                    ? BigDecimal.valueOf(occupiedHouses * 100.0 / total).setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            statsVO.setOccupancyRate(occupancy);
            statsVO.setDeviceOnlineRate(totalCamera > 0
                    ? BigDecimal.valueOf(onlineCamera * 100.0 / totalCamera).setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO);
            vo.setStats(statsVO);

            // ============================================================
            // 补 2：DashboardAccessTrendVO 近 7 日通行趋势（双字段名兼容前端 xAxis/inList/outList 和后端 dates/inData/outData）
            // ============================================================
            DashboardAccessTrendVO trendVO = new DashboardAccessTrendVO();
            DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("MM-dd");
            List<String> dates = new ArrayList<>();
            List<Long> inList = new ArrayList<>();
            List<Long> outList = new ArrayList<>();
            LocalDate start7 = today.minusDays(6);
            try {
                List<InOutRecord> allRecordList = null;
                try {
                    LambdaQueryWrapper<InOutRecord> qw = new LambdaQueryWrapper<>();
                    qw.ge(InOutRecord::getPassTime, start7.atStartOfDay());
                    qw.le(InOutRecord::getPassTime, endOfDay);
                    allRecordList = inOutRecordMapper.selectList(qw);
                } catch (Exception ignored) {}
                Map<String, long[]> dayMap = new LinkedHashMap<>();
                for (int i = 6; i >= 0; i--) {
                    dayMap.put(today.minusDays(i).format(dayFmt), new long[]{0, 0});
                }
                if (allRecordList != null) {
                    for (InOutRecord r : allRecordList) {
                        if (r == null || r.getPassTime() == null) continue;
                        String d = r.getPassTime().toLocalDate().format(dayFmt);
                        long[] arr = dayMap.get(d);
                        if (arr == null) continue;
                        String dir = r.getDirection();
                        if ("进".equals(dir) || "入".equals(dir) || "IN".equalsIgnoreCase(dir)) arr[0]++;
                        else if ("出".equals(dir) || "OUT".equalsIgnoreCase(dir)) arr[1]++;
                        else arr[0]++;
                    }
                }
                for (Map.Entry<String, long[]> e : dayMap.entrySet()) {
                    dates.add(e.getKey());
                    inList.add(e.getValue()[0]);
                    outList.add(e.getValue()[1]);
                }
            } catch (Exception e) {
                for (int i = 6; i >= 0; i--) {
                    dates.add(today.minusDays(i).format(dayFmt));
                    inList.add(0L);
                    outList.add(0L);
                }
            }
            trendVO.setDates(dates);
            trendVO.setInData(inList);
            trendVO.setOutData(outList);
            vo.setAccessTrend(trendVO);

            // ============================================================
            // 补 3：住户年龄分布 ageDistribution（6 个固定年龄段）
            // ============================================================
            List<ChartVO> ageList = new ArrayList<>();
            try {
                long[] bucket = new long[]{0, 0, 0, 0, 0, 0}; // 0-17/18-30/31-45/46-60/61-75/76+
                if (allPersonList != null) {
                    for (Person p : allPersonList) {
                        if (p == null || p.getAge() == null) continue;
                        int a = p.getAge();
                        if (a <= 0) continue;
                        if (a <= 17) bucket[0]++;
                        else if (a <= 30) bucket[1]++;
                        else if (a <= 45) bucket[2]++;
                        else if (a <= 60) bucket[3]++;
                        else if (a <= 75) bucket[4]++;
                        else bucket[5]++;
                    }
                }
                ageList.add(new ChartVO("18岁以下", bucket[0]));
                ageList.add(new ChartVO("18-30岁", bucket[1]));
                ageList.add(new ChartVO("31-45岁", bucket[2]));
                ageList.add(new ChartVO("46-60岁", bucket[3]));
                ageList.add(new ChartVO("61-75岁", bucket[4]));
                ageList.add(new ChartVO("76岁以上", bucket[5]));
            } catch (Exception e) {
                ageList.add(new ChartVO("18岁以下", 0L));
                ageList.add(new ChartVO("18-30岁", 0L));
                ageList.add(new ChartVO("31-45岁", 0L));
                ageList.add(new ChartVO("46-60岁", 0L));
                ageList.add(new ChartVO("61-75岁", 0L));
                ageList.add(new ChartVO("76岁以上", 0L));
            }
            vo.setAgeDistribution(ageList);

            // ============================================================
            // 补 4：报修类型统计 repairTypeStats
            // ============================================================
            List<ChartVO> repairTypeList = new ArrayList<>();
            try {
                Map<String, Long> typeMap = new LinkedHashMap<>();
                typeMap.put("水电维修", 0L);
                typeMap.put("家电维修", 0L);
                typeMap.put("管道疏通", 0L);
                typeMap.put("门窗修缮", 0L);
                typeMap.put("其他", 0L);
                List<Repair> allRepairs = null;
                try {
                    LambdaQueryWrapper<Repair> qw = new LambdaQueryWrapper<>();
                    allRepairs = repairMapper.selectList(qw);
                } catch (Exception ignored) {}
                if (allRepairs != null) {
                    for (Repair r : allRepairs) {
                        if (r == null) continue;
                        String t = r.getType();
                        if (!StringUtils.hasText(t)) t = "其他";
                        if (typeMap.containsKey(t)) {
                            typeMap.put(t, typeMap.get(t) + 1);
                        } else {
                            typeMap.put(t, typeMap.getOrDefault(t, 0L) + 1);
                        }
                    }
                }
                for (Map.Entry<String, Long> e : typeMap.entrySet()) {
                    repairTypeList.add(new ChartVO(e.getKey(), e.getValue()));
                }
            } catch (Exception e) {
                repairTypeList.add(new ChartVO("水电维修", 0L));
                repairTypeList.add(new ChartVO("家电维修", 0L));
                repairTypeList.add(new ChartVO("管道疏通", 0L));
                repairTypeList.add(new ChartVO("门窗修缮", 0L));
                repairTypeList.add(new ChartVO("其他", 0L));
            }
            vo.setRepairTypeStats(repairTypeList);

            // ============================================================
            // 补 5：楼栋入住率 buildingOccupancy（每栋一个百分比）
            // ============================================================
            List<ChartVO> buildingList = new ArrayList<>();
            try {
                Map<String, long[]> bm = new LinkedHashMap<>(); // [房屋数, 入住数]
                if (allHouseList != null) {
                    for (House h : allHouseList) {
                        if (h == null) continue;
                        String b = StringUtils.hasText(h.getBuilding()) ? h.getBuilding() : "未分组";
                        long[] arr = bm.computeIfAbsent(b, k -> new long[]{0, 0});
                        arr[0]++;
                    }
                }
                if (allPersonList != null) {
                    Map<String, java.util.Set<String>> br = new LinkedHashMap<>();
                    for (Person p : allPersonList) {
                        if (p == null) continue;
                        String b = StringUtils.hasText(p.getBuilding()) ? p.getBuilding() : "未分组";
                        String r = (p.getUnit() == null ? "" : p.getUnit()) + "|" + (p.getRoom() == null ? "" : p.getRoom());
                        br.computeIfAbsent(b, k -> new java.util.HashSet<>()).add(r);
                    }
                    for (Map.Entry<String, java.util.Set<String>> e : br.entrySet()) {
                        long[] arr = bm.computeIfAbsent(e.getKey(), k -> new long[]{0, 0});
                        arr[1] = e.getValue().size();
                    }
                }
                if (bm.isEmpty()) {
                    buildingList.add(new ChartVO("1栋", 0L));
                    buildingList.add(new ChartVO("2栋", 0L));
                    buildingList.add(new ChartVO("3栋", 0L));
                } else {
                    List<Map.Entry<String, long[]>> sorted = bm.entrySet().stream().sorted(Map.Entry.comparingByKey()).collect(Collectors.toList());
                    for (Map.Entry<String, long[]> e : sorted) {
                        long tot = e.getValue()[0];
                        long occ = e.getValue()[1];
                        long rate = tot > 0 ? Math.round(occ * 100.0 / tot) : 0L;
                        buildingList.add(new ChartVO(e.getKey(), rate));
                    }
                }
            } catch (Exception e) {
                buildingList.add(new ChartVO("1栋", 0L));
                buildingList.add(new ChartVO("2栋", 0L));
                buildingList.add(new ChartVO("3栋", 0L));
            }
            vo.setBuildingOccupancy(buildingList);
        } catch (Exception e) {
            log.error("Dashboard getStatistics 异常: {}", e.getMessage(), e);
            if (vo.getPersonCount() == null) vo.setPersonCount(0L);
            if (vo.getHouseCount() == null) vo.setHouseCount(0L);
            if (vo.getPendingRepairCount() == null) vo.setPendingRepairCount(0L);
            if (vo.getOverduePaymentCount() == null) vo.setOverduePaymentCount(0L);
            if (vo.getUnpaidAmount() == null) vo.setUnpaidAmount(BigDecimal.ZERO);
            if (vo.getOnlineCameraCount() == null) vo.setOnlineCameraCount(0L);
            if (vo.getTodayVisitorCount() == null) vo.setTodayVisitorCount(0L);
            if (vo.getTodayAccessCount() == null) vo.setTodayAccessCount(0L);
            if (vo.getAgeDistribution() == null) {
                List<ChartVO> def = new ArrayList<>();
                def.add(new ChartVO("18岁以下", 0L));
                def.add(new ChartVO("18-30岁", 0L));
                def.add(new ChartVO("31-45岁", 0L));
                def.add(new ChartVO("46-60岁", 0L));
                def.add(new ChartVO("61-75岁", 0L));
                def.add(new ChartVO("76岁以上", 0L));
                vo.setAgeDistribution(def);
            }
            if (vo.getRepairTypeStats() == null) vo.setRepairTypeStats(new ArrayList<>());
            if (vo.getBuildingOccupancy() == null) vo.setBuildingOccupancy(new ArrayList<>());
        }
        return vo;
    }

    @Override
    public List<InOutRecordVO> latestAccessRecords(int limit) {
        try {
            return inOutRecordService.latestRecords(limit);
        } catch (Exception e) {
            log.error("Dashboard latestAccessRecords 异常: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<RepairVO> pendingRepairs(int limit) {
        try {
            LambdaQueryWrapper<Repair> qw = new LambdaQueryWrapper<>();
            qw.in(Repair::getStatus, "待处理", "处理中");
            qw.orderByDesc(Repair::getCreateTime);
            qw.last("LIMIT " + Math.max(0, limit));
            List<Repair> list = repairMapper.selectList(qw);
            if (list == null || list.isEmpty()) return Collections.emptyList();
            return list.stream().map(repair -> {
                RepairVO vo = new RepairVO();
                org.springframework.beans.BeanUtils.copyProperties(repair, vo);
                return vo;
            }).collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Dashboard pendingRepairs 异常: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }
}
