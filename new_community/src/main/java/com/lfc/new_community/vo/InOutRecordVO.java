package com.lfc.new_community.vo;

import com.lfc.new_community.entity.InOutRecord;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class InOutRecordVO extends InOutRecord {

    private String directionTag;
}
