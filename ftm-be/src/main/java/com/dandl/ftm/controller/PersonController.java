package com.dandl.ftm.controller;

import com.dandl.ftm.pojo.dto.DeletePersonDto;
import com.dandl.ftm.pojo.model.Person;
import com.dandl.ftm.pojo.vo.PersonVO;
import com.dandl.ftm.response.Result;
import com.dandl.ftm.service.PersonService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import com.dandl.ftm.util.JwtUtil;

@RestController
@RequestMapping("/person")
public class PersonController {

    @Autowired
    private PersonService personService;

    @PostMapping("/addPerson")
    public Result<String> addPerson(@RequestBody Person person, HttpServletRequest request) {

        Long fridgeId = JwtUtil.getFridgeIdForSQL(request);

        // 设置fridgeId到person对象
        person.setFridgePersonId(fridgeId);
        if(personService.addPerson(person)){
            return Result.success("人员添加成功", null);
        }else{
            return Result.fail(400, "人员添加失败");
        }
    }

    // 修改人员信息
    @PostMapping("/changePersonInfo")
    public Result<String> changePersonInfo(@RequestBody Person person, HttpServletRequest request) {
        Long fridgeId = JwtUtil.getFridgeIdForSQL(request);
        // 设置fridgeId到person对象
        person.setFridgePersonId(fridgeId);
        System.out.println(person);
        if(personService.updatePerson(person)){
            return Result.success("人员信息修改成功", null);
        }else{
            return Result.fail(400, "人员信息修改失败");
        }
    }

    // 删除人员（逻辑删除）
    @PostMapping("/deletePerson")
    public Result<String> deletePerson(@RequestBody DeletePersonDto deletePersonDto, HttpServletRequest request) {

        Long fridgeId = JwtUtil.getFridgeIdForSQL(request);
        System.out.println(fridgeId);
        deletePersonDto.setFridgePersonId(fridgeId);
        System.out.println(deletePersonDto);
        if(personService.deletePerson(deletePersonDto)){
            return Result.success("人员删除成功", null);
        }else{
            return Result.fail(400, "人员删除失败");
        }
    }

    // 查询所有人员
    @GetMapping("/getAll")
    public Result<List<PersonVO>> getAll(HttpServletRequest request) {
        Long fridgeId = JwtUtil.getFridgeIdForSQL(request);
        List<PersonVO> persons = personService.getAllPersons(fridgeId);
        return Result.success("查询所有人员成功", persons);
    }

    // 查询多个特定人员
    @GetMapping("/getSome")
    public Result<List<PersonVO>> getSome(@RequestParam List<String> person_name,HttpServletRequest request) {
        Long fridgeId = JwtUtil.getFridgeIdForSQL(request);
        List<PersonVO> persons = personService.getSomePersons(person_name,fridgeId);
        return Result.success("查询多个特定人员成功", persons);
    }
}
