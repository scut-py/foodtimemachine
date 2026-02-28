package com.dandl.ftm.service.impl;

import com.dandl.ftm.mapper.FoodMapper;
import com.dandl.ftm.pojo.dto.AddFoodDto;
import com.dandl.ftm.pojo.dto.DeleteFoodDto;
import com.dandl.ftm.pojo.dto.FindFoodDto;
import com.dandl.ftm.pojo.dto.UpdateFoodDto;
import com.dandl.ftm.pojo.vo.FindFoodVO;
import com.dandl.ftm.pojo.vo.FoodNameVO;
import com.dandl.ftm.pojo.vo.FoodVO;
import com.dandl.ftm.service.FoodService;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Service
public class FoodServiceImpl implements FoodService {

    @Autowired
    private FoodMapper foodMapper;
    @Override
    public boolean addFood(AddFoodDto addFoodDto) {
        return foodMapper.addFood(addFoodDto) > 0;
    }
    @Override
    public List<FoodVO> getAllFoods(Long fridgeId) {
        return foodMapper.getAllFoods(fridgeId);
    }
    @Override
    public List<FindFoodVO> getSomeFoods(FindFoodDto findFoodDto) {
        return foodMapper.getSomeFoods(findFoodDto);
    }
    @Override
    public boolean updateFood(UpdateFoodDto updateFoodDto) {
        return foodMapper.updateFood(updateFoodDto) > 0;
    }
    @Override
    public boolean deleteFood(DeleteFoodDto deleteFoodDto) {
        return foodMapper.deleteFood(deleteFoodDto) > 0;
    }

     @Override
    public List<FoodNameVO> getAllFoodsName(Long fridgeId) {
        return foodMapper.getAllFoodsName(fridgeId);
    }
}
