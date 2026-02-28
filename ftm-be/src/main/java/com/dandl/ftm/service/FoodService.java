package com.dandl.ftm.service;


import com.dandl.ftm.pojo.dto.AddFoodDto;
import com.dandl.ftm.pojo.dto.DeleteFoodDto;
import com.dandl.ftm.pojo.dto.FindFoodDto;
import com.dandl.ftm.pojo.dto.UpdateFoodDto;
import com.dandl.ftm.pojo.vo.FindFoodVO;
import com.dandl.ftm.pojo.vo.FoodNameVO;
import com.dandl.ftm.pojo.vo.FoodVO;

import java.util.List;

public interface FoodService {
    boolean addFood(AddFoodDto addFoodDto);

    List<FoodVO> getAllFoods(Long fridgeId);
     List<FindFoodVO> getSomeFoods(FindFoodDto findFoodDto);

    boolean updateFood(UpdateFoodDto updateFoodDto);

    boolean deleteFood(DeleteFoodDto deleteFoodDto);
     List<FoodNameVO> getAllFoodsName(Long fridgeId);
}
