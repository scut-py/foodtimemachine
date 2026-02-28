package com.dandl.ftm.service.impl;

import com.dandl.ftm.mapper.RecipeMapper;
import com.dandl.ftm.pojo.dto.DeleteRecipeDto;
import com.dandl.ftm.pojo.model.Recipe;
import com.dandl.ftm.pojo.vo.RecipeVO;
import com.dandl.ftm.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecipeServiceImpl implements RecipeService {
    @Autowired
    private RecipeMapper recipeMapper;
    @Override
    public boolean starRecipe(Recipe recipe) {
        return recipeMapper.starRecipe(recipe) > 0;
    }

    @Override
    public boolean deleteRecipe(DeleteRecipeDto deleteRecipeDto) {
        return recipeMapper.deleteRecipe(deleteRecipeDto) > 0;
    }
    @Override
    public List<RecipeVO> getAllRecipes(Long fridgeId) {
        return recipeMapper.getAllRecipes(fridgeId);
    }
}
