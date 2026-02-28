package com.dandl.ftm.util;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.dandl.ftm.constant.AliConstant;
import com.dandl.ftm.pojo.model.Recipe;
import com.dandl.ftm.pojo.vo.RecipeVO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
public class AliUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static String parseRecipesFromResponse(String apiResponseString) {
        try {
            // 1. 将字符串解析为JsonNode
            JsonNode rootNode = objectMapper.readTree(apiResponseString);

            // 2. 提取output.choices[0].message.content字段
            JsonNode contentNode = rootNode.path("output")
                    .path("choices")
                    .get(0)
                    .path("message")
                    .path("content");

            if (contentNode.isMissingNode()) {
                throw new RuntimeException("未找到食谱内容");
            }

            // 3. content字段本身已经是JSON字符串，直接返回
            String recipesJson = contentNode.asText();

            // 验证是否是有效的JSON
            objectMapper.readTree(recipesJson);

            return recipesJson;

        } catch (Exception e) {
            throw new RuntimeException("解析食谱数据失败: " + e.getMessage(), e);
        }
    }


    public static List<RecipeVO> extractRecipes(String recipesJson) {
        List<RecipeVO> recipes = new ArrayList<>();

        try {
            JsonNode rootNode = objectMapper.readTree(recipesJson);
            JsonNode recipesNode = rootNode.path("食谱");

            if (recipesNode.isArray()) {
                for (JsonNode recipeNode : recipesNode) {
                    RecipeVO recipe = new RecipeVO();
                    recipe.setRecipeName(recipeNode.path("食谱名称").asText());
                    recipe.setRecipeFoods(recipeNode.path("食谱食材").asText());
                    recipe.setRecipePersons(recipeNode.path("食谱人名").asText());
                    recipe.setRecipeSteps(recipeNode.path("食谱步骤").asText());
                    recipes.add(recipe);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("提取食谱信息失败: " + e.getMessage(), e);
        }

        return recipes;
    }

    /**
     * 完整的处理流程：从原始响应到食谱对象列表
     * @param apiResponseString API原始响应字符串
     * @return 食谱对象列表
     */
    public static List<RecipeVO> processRecipeResponse(String apiResponseString) {
        String recipesJson = parseRecipesFromResponse(apiResponseString);
        return extractRecipes(recipesJson);
    }



    public static GenerationResult callWithMessage(String FoodAndPerson) throws ApiException, NoApiKeyException, InputRequiredException {
        Generation gen = new Generation();
        Message systemMsg = Message.builder()
                .role(Role.SYSTEM.getValue())
                .content(AliConstant.ROLE)
                .build();
        Message userMsg = Message.builder()
                .role(Role.USER.getValue())
                .content(FoodAndPerson + AliConstant.QUESTION)
                .build();
        GenerationParam param = GenerationParam.builder()
                .apiKey(AliConstant.DASHSCOPE_API_KEY)
                .model(AliConstant.DASHSCOPE_MODEL)
                .messages(Arrays.asList(systemMsg, userMsg))
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .build();
        return gen.call(param);
    }


}
