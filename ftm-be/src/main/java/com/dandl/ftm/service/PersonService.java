package com.dandl.ftm.service;

import com.dandl.ftm.pojo.dto.DeletePersonDto;
import com.dandl.ftm.pojo.model.Person;
import com.dandl.ftm.pojo.vo.PersonVO;

import java.util.List;

public interface PersonService {
    boolean addPerson(Person person);
    boolean updatePerson(Person person);
    boolean deletePerson(DeletePersonDto deletePersonDto);
    List<PersonVO> getAllPersons(Long fridgeId);
    List<PersonVO> getSomePersons(List<String> names,Long fridgeId);
}
