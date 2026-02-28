package com.dandl.ftm.controller;

import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.utils.JsonUtils;
import com.dandl.ftm.pojo.dto.DeleteRecipeDto;
import com.dandl.ftm.pojo.dto.StarRecipeDto;
import com.dandl.ftm.pojo.dto.UpdateFoodDto;
import com.dandl.ftm.pojo.model.Person;
import com.dandl.ftm.pojo.model.Recipe;
import com.dandl.ftm.pojo.vo.RecipeVO;
import com.dandl.ftm.response.Result;
import com.dandl.ftm.service.RecipeService;
import com.dandl.ftm.util.AliUtil;
import com.dandl.ftm.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/recipe")
public class RecipeController {
    @Autowired
    private RecipeService recipeService;

    @PostMapping("/generateRecipe")
    public Result<List<RecipeVO>> generateRecipe(@RequestBody String FoodAndPerson) throws ApiException, NoApiKeyException, InputRequiredException {

        GenerationResult result = AliUtil.callWithMessage(FoodAndPerson);
        String apiResponse = JsonUtils.toJson(result);
        List<RecipeVO> recipes = AliUtil.processRecipeResponse(apiResponse);
        return Result.success("生成食谱成功", recipes);
    }

    @PostMapping("/starRecipe")
    public Result<String> starRecipe(@RequestBody StarRecipeDto starRecipeDto, HttpServletRequest request)  {

        Long fridgeId = JwtUtil.getFridgeIdForSQL(request);
        Recipe recipe = new Recipe();
        recipe.setFridgeRecipeId(fridgeId);
        recipe.setRecipeName(starRecipeDto.getRecipeName());
        recipe.setRecipeFoods(starRecipeDto.getRecipeFoods());
        recipe.setRecipePersons(starRecipeDto.getRecipePersons());
        recipe.setRecipeSteps(starRecipeDto.getRecipeSteps());
        boolean isSuccess = recipeService.starRecipe(recipe);
        if(isSuccess){
            return Result.success("收藏食谱成功");
        }
        return Result.fail("收藏食谱失败");
    }

    @PostMapping("/deleteRecipe")
    public Result<String> deleteRecipe(@RequestBody DeleteRecipeDto deleteRecipeDto, HttpServletRequest request)  {

        Long fridgeId = JwtUtil.getFridgeIdForSQL(request);
        deleteRecipeDto.setFridgeRecipeId(fridgeId);
        boolean isSuccess = recipeService.deleteRecipe(deleteRecipeDto);
        if(isSuccess){
            return Result.success("删除食谱成功");
        }
        return Result.fail("删除食谱失败");
    }

    @GetMapping("/getAll")
    public Result<List<RecipeVO>> getAllRecipes(HttpServletRequest request)  {

        Long fridgeId = JwtUtil.getFridgeIdForSQL(request);
        List<RecipeVO> recipes = recipeService.getAllRecipes(fridgeId);
        if(recipes != null){
            return Result.success("获取食谱成功", recipes);
        }
        return Result.fail("获取食谱失败");
    }
}