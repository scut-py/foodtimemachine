package com.dandl.ftm.mapper;

import com.dandl.ftm.pojo.dto.DeletePersonDto;
import com.dandl.ftm.pojo.model.Person;
import com.dandl.ftm.pojo.vo.PersonVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface PersonMapper {

    int addPerson(Person person);

    int updatePerson(Person person);

    int deletePerson(DeletePersonDto deletePersonDto);

    List<PersonVO> getAllPersons(Long fridgeId);

    List<PersonVO> getSomePersons(@Param("names") List<String> names,Long fridgeId);
}
