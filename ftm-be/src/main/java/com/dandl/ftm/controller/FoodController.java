package com.dandl.ftm.controller;

import com.dandl.ftm.constant.BaiduConstant;
import com.dandl.ftm.pojo.dto.*;
import com.dandl.ftm.pojo.vo.FindFoodVO;
import com.dandl.ftm.pojo.vo.FoodNameVO;
import com.dandl.ftm.pojo.vo.FoodVO;
import com.dandl.ftm.response.Result;
import com.dandl.ftm.service.FoodService;
import com.dandl.ftm.service.OSSService;
import com.dandl.ftm.util.BaiduUtil;
import com.dandl.ftm.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/food")
public class FoodController {

    @Autowired
    private FoodService foodService;
    @Autowired
    private OSSService ossService;

    @PostMapping("/addFood")
    public Result<String> addFood(@RequestParam MultipartFile foodImage, HttpServletRequest request) throws IOException ,InterruptedException {

        Long fridgeId = JwtUtil.getFridgeIdForSQL(request);
        String imagePath = ossService.ossUploadFile(foodImage, request);
        String base64Image = BaiduUtil.getFileContentAsBase64(imagePath);
        String textpath = BaiduUtil.saveEncodeToFile(base64Image,request);
        String taskId = BaiduUtil.submitRequest(base64Image,BaiduConstant.QUESTION);
        String result = BaiduUtil.getResult(taskId);

        ParseJsonFoodDto parseJsonFoodDto = BaiduUtil.parseJsonFromResult(result);

        AddFoodDto addFoodDto = new AddFoodDto();
        addFoodDto.setFoodName(parseJsonFoodDto.getFoodName());
        addFoodDto.setFoodFreshness(parseJsonFoodDto.getFreshness());
        addFoodDto.setFoodSource(parseJsonFoodDto.getSource());
        addFoodDto.setFoodIngredient(parseJsonFoodDto.getIngredient());
        addFoodDto.setFoodImageUrl(imagePath);
        addFoodDto.setFoodEncodeUrl(textpath);
        addFoodDto.setFridgeFoodId(fridgeId);
        foodService.addFood(addFoodDto);
        // 返回存储路径
        return Result.success("食物图片上传成功");
    }


    @GetMapping("/getAllFoods")
    public Result<List<FoodVO>> getAllFoods(HttpServletRequest request) {
        Long fridgeId = JwtUtil.getFridgeIdForSQL(request);
        List<FoodVO> foodS = foodService.getAllFoods(fridgeId);
        return Result.success("获取所有食物成功",foodS);
    }


     @GetMapping("/getAllFoodsName")
    public Result<List<FoodNameVO>> getAllFoodsName(HttpServletRequest request) {
        Long fridgeId = JwtUtil.getFridgeIdForSQL(request);
        List<FoodNameVO> foodS = foodService.getAllFoodsName(fridgeId);
        return Result.success("获取所有食物名称成功",foodS);
    }


    @PostMapping("/getSomeFoods")
    public Result<List<FindFoodVO>> getSomeFoods(@RequestBody FindFoodDto findFoodDto, HttpServletRequest request) {
        Long fridgeId = JwtUtil.getFridgeIdForSQL(request);
        findFoodDto.setFridgeFoodId(fridgeId);
        List<FindFoodVO> foodS = foodService.getSomeFoods(findFoodDto);
        return Result.success("获取特定食物成功",foodS);
    }
    @PostMapping("/updateFood")
    public Result<String> updateFood(@RequestBody UpdateFoodDto updateFoodDto, HttpServletRequest request) {
        Long fridgeId = JwtUtil.getFridgeIdForSQL(request);
        updateFoodDto.setFridgeFoodId(fridgeId);
        boolean isSuccess = foodService.updateFood(updateFoodDto);
        if (isSuccess) {
            return Result.success("更新食物成功");
        } else {
            return Result.fail("更新食物失败");
        }
    }
    @PostMapping("/deleteFood")
    public Result<String> deleteFood(@RequestBody DeleteFoodDto deleteFoodDto, HttpServletRequest request) {
        Long fridgeId = JwtUtil.getFridgeIdForSQL(request);
        deleteFoodDto.setFridgeFoodId(fridgeId);
        boolean isSuccess = foodService.deleteFood(deleteFoodDto);
        if (isSuccess) {
            return Result.success("删除食物成功");
        } else {
            return Result.fail("删除食物失败");
        }
    }
}
