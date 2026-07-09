package com.lfc.new_community.vo;

import com.lfc.new_community.entity.Repair;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class RepairVO extends Repair {

    private String priorityColor;
}
