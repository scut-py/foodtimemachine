package com.dandl.ftm.mapper;

import com.dandl.ftm.pojo.model.Fridge;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FridgeMapper {
    Fridge findByEmail(@Param("email") String email);
    Fridge findById(@Param("id") Long id);
    int insert(Fridge fridge);
    int updatePasswordByEmail(@Param("email") String email, @Param("password") String password);
    int softDeleteByEmail(@Param("email") String email);
    int updateNameById(@Param("id") Long id, @Param("name") String name);
}
