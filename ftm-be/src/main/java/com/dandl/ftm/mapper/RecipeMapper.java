package com.dandl.ftm.mapper;

import com.dandl.ftm.pojo.dto.DeleteRecipeDto;
import com.dandl.ftm.pojo.model.Recipe;
import com.dandl.ftm.pojo.vo.PersonVO;
import com.dandl.ftm.pojo.vo.RecipeVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface RecipeMapper {

    int starRecipe(Recipe recipe);
    int deleteRecipe(DeleteRecipeDto deleteRecipeDto);

    List<RecipeVO> getAllRecipes(Long fridgeId);
}
