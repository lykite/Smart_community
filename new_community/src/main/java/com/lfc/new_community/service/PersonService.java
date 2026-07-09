package com.lfc.new_community.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.lfc.new_community.entity.Person;
import com.lfc.new_community.form.PersonAddForm;
import com.lfc.new_community.form.PersonListForm;
import com.lfc.new_community.vo.PersonVO;

import java.util.List;

public interface PersonService extends IService<Person> {

    IPage<PersonVO> pageList(PersonListForm form);

    boolean saveWithFace(PersonAddForm form);

    boolean updateWithFace(Person person);

    List<Person> listByBuilding(String building);
}
