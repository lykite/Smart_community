package com.lfc.new_community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lfc.new_community.entity.Person;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PersonMapper extends BaseMapper<Person> {
}
