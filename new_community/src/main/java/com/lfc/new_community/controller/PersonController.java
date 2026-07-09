package com.lfc.new_community.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.lfc.new_community.annotation.LogAnnotation;
import com.lfc.new_community.util.Result;
import com.lfc.new_community.entity.Person;
import com.lfc.new_community.form.PersonAddForm;
import com.lfc.new_community.form.PersonListForm;
import com.lfc.new_community.service.PersonService;
import com.lfc.new_community.vo.PageVO;
import com.lfc.new_community.vo.PersonVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "物业管理-住户管理")
@RestController
@RequestMapping
public class PersonController {

    @Autowired
    private PersonService personService;

    @Operation(summary = "住户列表查询")
    @GetMapping("/person/list")
    public Result<PageVO<PersonVO>> list(@ModelAttribute PersonListForm form) {
        IPage<PersonVO> page = personService.pageList(form);
        PageVO<PersonVO> pageVO = new PageVO<>();
        pageVO.setList(page.getRecords());
        pageVO.setTotal(page.getTotal());
        return Result.success(pageVO);
    }

    @Operation(summary = "住户详情")
    @GetMapping("/person/{id}")
    public Result<Person> detail(@PathVariable Long id) {
        return Result.success(personService.getById(id));
    }

    @Operation(summary = "新增住户(含人脸注册)")
    @LogAnnotation(value = "新增住户", type = 2)
    @PostMapping("/person/add")
    public Result<Void> add(@ModelAttribute @Valid PersonAddForm form) {
        personService.saveWithFace(form);
        return Result.success();
    }

    @Operation(summary = "编辑住户")
    @LogAnnotation(value = "编辑住户", type = 3)
    @PutMapping("/person/update")
    public Result<Void> update(@RequestBody Person person) {
        personService.updateWithFace(person);
        return Result.success();
    }

    @Operation(summary = "删除住户")
    @LogAnnotation(value = "删除住户", type = 4)
    @DeleteMapping("/person/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        personService.removeById(id);
        return Result.success();
    }

    @Operation(summary = "按楼栋查询住户列表")
    @GetMapping("/person/list-by-building")
    public Result<List<Person>> listByBuilding(@RequestParam String building) {
        return Result.success(personService.listByBuilding(building));
    }
}
