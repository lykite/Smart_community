package com.lfc.new_community.vo;

import com.lfc.new_community.entity.Person;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PersonVO extends Person {

    private String ageGroup;

    private String buildingFull;
}
