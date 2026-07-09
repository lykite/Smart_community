package com.lfc.new_community.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CommunityMapDataVO {

    private CommunityMapInfo community;

    private List<ResidentMapMarker> residents;

    @Data
    public static class CommunityMapInfo {
        private Long id;
        private String name;
        private String address;
        private String contactPhone;
        private String description;
        private Integer buildingCount;
        private Integer houseCount;
        private Integer residentCount;
        private BigDecimal longitude;
        private BigDecimal latitude;
    }

    @Data
    public static class ResidentMapMarker {
        private Long id;
        private String name;
        private String gender;
        private Integer age;
        private String phone;
        private String building;
        private String unit;
        private String room;
        private String moveInDate;
        private BigDecimal longitude;
        private BigDecimal latitude;
    }
}
