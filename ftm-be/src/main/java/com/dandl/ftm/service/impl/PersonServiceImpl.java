package com.dandl.ftm.service.impl;

import com.dandl.ftm.mapper.PersonMapper;
import com.dandl.ftm.pojo.dto.DeletePersonDto;
import com.dandl.ftm.pojo.model.Person;
import com.dandl.ftm.pojo.vo.PersonVO;
import com.dandl.ftm.service.PersonService;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;

@Service
public class PersonServiceImpl implements PersonService {

    @Autowired
    private PersonMapper personMapper;

    @Override
    public boolean addPerson(Person person) {

        return personMapper.addPerson(person) > 0;
    }

    @Override
    public boolean updatePerson(Person person) {
        return personMapper.updatePerson(person) > 0;
    }

    @Override
    public boolean deletePerson(DeletePersonDto deletePersonDto) {
        return personMapper.deletePerson(deletePersonDto) > 0;
    }

    @Override
    public List<PersonVO> getAllPersons(Long fridgeId) {
        return personMapper.getAllPersons(fridgeId);
    }

    @Override
    public List<PersonVO> getSomePersons(List<String> names,Long fridgeId) {
        return personMapper.getSomePersons(names,fridgeId);
    }
}
