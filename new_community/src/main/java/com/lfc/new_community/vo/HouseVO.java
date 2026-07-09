package com.lfc.new_community.vo;

import com.lfc.new_community.entity.House;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class HouseVO extends House {

    private BigDecimal occupancyRate;
}
