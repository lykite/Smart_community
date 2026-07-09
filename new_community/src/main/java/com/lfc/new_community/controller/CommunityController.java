package com.lfc.new_community.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lfc.new_community.annotation.LogAnnotation;
import com.lfc.new_community.util.Result;
import com.lfc.new_community.entity.Community;
import com.lfc.new_community.entity.Person;
import com.lfc.new_community.service.CommunityService;
import com.lfc.new_community.service.PersonService;
import com.lfc.new_community.vo.CommunityMapDataVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "物业管理-小区信息")
@RestController
@RequestMapping
public class CommunityController {

    @Autowired
    private CommunityService communityService;

    @Autowired
    private PersonService personService;

    @Operation(summary = "获取当前小区信息")
    @GetMapping("/community/current")
    public Result<Community> current() {
        return Result.success(communityService.getCurrent());
    }

    @Operation(summary = "更新小区信息")
    @LogAnnotation(value = "更新小区信息", type = 3)
    @PutMapping("/community/update")
    public Result<Void> update(@RequestBody Community community) {
        communityService.updateById(community);
        return Result.success();
    }

    @Operation(summary = "获取小区地图所需数据（小区中心+全部住户坐标）")
    @GetMapping("/community/map-data")
    public Result<CommunityMapDataVO> mapData() {
        Community community = communityService.getCurrent();
        if (community == null) {
            return Result.success(new CommunityMapDataVO());
        }

        CommunityMapDataVO vo = new CommunityMapDataVO();
        CommunityMapDataVO.CommunityMapInfo cInfo = new CommunityMapDataVO.CommunityMapInfo();
        BeanUtils.copyProperties(community, cInfo);
        if (cInfo.getLongitude() == null || cInfo.getLatitude() == null) {
            cInfo.setLongitude(new BigDecimal("116.40769"));
            cInfo.setLatitude(new BigDecimal("39.90943"));
        }
        vo.setCommunity(cInfo);

        LambdaQueryWrapper<Person> qw = new LambdaQueryWrapper<>();
        qw.eq(Person::getDeleted, 0);
        qw.eq(Person::getStatus, 1);
        List<Person> persons = personService.list(qw);
        List<CommunityMapDataVO.ResidentMapMarker> markers = new ArrayList<>();

        Map<String, double[]> buildingOffset = buildBuildingOffset(
                cInfo.getLongitude().doubleValue(),
                cInfo.getLatitude().doubleValue()
        );

        if (persons != null) {
            for (Person p : persons) {
                CommunityMapDataVO.ResidentMapMarker m = new CommunityMapDataVO.ResidentMapMarker();
                BeanUtils.copyProperties(p, m);
                LocalDate moveIn = p.getMoveInDate();
                m.setMoveInDate(moveIn != null ? moveIn.toString() : "");
                if (m.getLongitude() == null || m.getLatitude() == null) {
                    String b = StringUtils.hasText(p.getBuilding()) ? p.getBuilding() : "default";
                    double[] offset = buildingOffset.get(b);
                    if (offset == null) offset = buildingOffset.get("default");
                    String room = StringUtils.hasText(p.getRoom()) ? p.getRoom() : "101";
                    int roomNum;
                    try {
                        roomNum = Integer.parseInt(room.replaceAll("[^0-9]", ""));
                    } catch (Exception e) {
                        roomNum = Math.abs(room.hashCode() % 100);
                    }
                    double dLng = offset[0] + (roomNum % 10 - 5) * 0.00004;
                    double dLat = offset[1] + (roomNum / 10 - 5) * 0.00004;
                    m.setLongitude(BigDecimal.valueOf(cInfo.getLongitude().doubleValue() + dLng));
                    m.setLatitude(BigDecimal.valueOf(cInfo.getLatitude().doubleValue() + dLat));
                }
                markers.add(m);
            }
        }
        vo.setResidents(markers);
        return Result.success(vo);
    }

    private Map<String, double[]> buildBuildingOffset(double cenLng, double cenLat) {
        Map<String, double[]> map = new HashMap<>();
        double step = 0.0007;
        String[][] layout = {
                {"1栋","1号楼","A栋"}, {"2栋","2号楼","B栋"}, {"3栋","3号楼","C栋"}, {"4栋","4号楼","D栋"},
                {"5栋","5号楼","E栋"}, {"6栋","6号楼","F栋"}, {"7栋","7号楼","G栋"}, {"8栋","8号楼","H栋"},
                {"9栋","9号楼","I栋"}, {"10栋","10号楼","J栋"}, {"11栋","11号楼","K栋"}, {"12栋","12号楼","L栋"}
        };
        for (int i = 0; i < layout.length; i++) {
            int row = i / 4;
            int col = i % 4;
            double dx = (col - 1.5) * step;
            double dy = (1.5 - row) * step;
            for (String name : layout[i]) {
                map.put(name, new double[]{dx, dy});
            }
        }
        map.put("default", new double[]{0.0, 0.0});
        return map;
    }
}

