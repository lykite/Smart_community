package com.lfc.new_community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lfc.new_community.configuration.FileUploadConfig;
import com.lfc.new_community.entity.Person;
import com.lfc.new_community.form.PersonAddForm;
import com.lfc.new_community.form.PersonListForm;
import com.lfc.new_community.mapper.PersonMapper;
import com.lfc.new_community.service.PersonService;
import com.lfc.new_community.util.FaceApiMock;
import com.lfc.new_community.vo.PersonVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PersonServiceImpl extends ServiceImpl<PersonMapper, Person> implements PersonService {

    @Autowired
    private FileUploadConfig fileUploadConfig;

    @Autowired
    private FaceApiMock faceApiMock;

    @Override
    public IPage<PersonVO> pageList(PersonListForm form) {
        LambdaQueryWrapper<Person> qw = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(form.getName())) {
            qw.like(Person::getName, form.getName());
        }
        if (StringUtils.hasText(form.getPhone())) {
            qw.like(Person::getPhone, form.getPhone());
        }
        if (StringUtils.hasText(form.getIdCard())) {
            qw.like(Person::getIdCard, form.getIdCard());
        }
        if (StringUtils.hasText(form.getBuilding())) {
            qw.eq(Person::getBuilding, form.getBuilding());
        }
        // Person.type 是 @TableField(exist = false)，数据库里无此列，不参与 SQL 条件过滤
        // if (form.getType() != null) {
        //     qw.eq(Person::getType, form.getType());
        // }
        qw.eq(Person::getDeleted, 0);
        qw.orderByDesc(Person::getCreateTime);
        Page<Person> page = new Page<>(form.getPageNo(), form.getPageSize());
        IPage<Person> personPage = this.page(page, qw);
        IPage<PersonVO> voPage = new Page<>(personPage.getCurrent(), personPage.getSize(), personPage.getTotal());
        List<PersonVO> voList = personPage.getRecords().stream().map(person -> {
            PersonVO vo = new PersonVO();
            BeanUtils.copyProperties(person, vo);
            return vo;
        }).collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveWithFace(PersonAddForm form) {
        Person person = new Person();
        BeanUtils.copyProperties(form, person);
        person.setDeleted(0);
        MultipartFile faceImg = form.getFaceImg();
        if (faceImg != null && !faceImg.isEmpty()) {
            String faceDir = fileUploadConfig.getFaceDir();
            File dir = new File(faceDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            String originalName = faceImg.getOriginalFilename();
            String ext = originalName != null && originalName.contains(".")
                    ? originalName.substring(originalName.lastIndexOf(".")) : ".jpg";
            String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
            File dest = new File(dir, fileName);
            try {
                faceImg.transferTo(dest);
                String relativePath = "/upload/face/" + fileName;
                person.setAvatar(relativePath);
                String faceId = faceApiMock.registerFace(relativePath, person.getName());
                person.setFaceId(faceId);
            } catch (Exception e) {
                throw new RuntimeException("人脸注册失败", e);
            }
        }
        return this.save(person);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateWithFace(Person person) {
        return this.updateById(person);
    }

    @Override
    public List<Person> listByBuilding(String building) {
        LambdaQueryWrapper<Person> qw = new LambdaQueryWrapper<>();
        qw.eq(Person::getBuilding, building);
        qw.eq(Person::getDeleted, 0);
        return this.list(qw);
    }
}
