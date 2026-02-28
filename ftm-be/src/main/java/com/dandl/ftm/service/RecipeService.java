package com.dandl.ftm.service;

import com.dandl.ftm.pojo.dto.DeleteRecipeDto;
import com.dandl.ftm.pojo.model.Recipe;
import com.dandl.ftm.pojo.vo.RecipeVO;

import java.util.List;

public interface RecipeService {

    boolean starRecipe(Recipe recipe);
    boolean deleteRecipe(DeleteRecipeDto deleteRecipeDto);
    List<RecipeVO> getAllRecipes(Long fridgeId);
}
