package com.dandl.ftm.mapper;

import com.dandl.ftm.pojo.dto.AddFoodDto;
import com.dandl.ftm.pojo.dto.DeleteFoodDto;
import com.dandl.ftm.pojo.dto.FindFoodDto;
import com.dandl.ftm.pojo.dto.UpdateFoodDto;
import com.dandl.ftm.pojo.vo.FindFoodVO;
import com.dandl.ftm.pojo.vo.FoodNameVO;
import com.dandl.ftm.pojo.vo.FoodVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface FoodMapper {
    int addFood(AddFoodDto addFoodDto);

    List<FoodVO> getAllFoods(Long fridgeId);

    List<FindFoodVO> getSomeFoods(FindFoodDto findFoodDto);

    int updateFood(UpdateFoodDto updateFoodDto);

    int deleteFood(DeleteFoodDto deleteFoodDto);
    List<FoodNameVO> getAllFoodsName(Long fridgeId);
}
