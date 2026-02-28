package com.dandl.ftm.util;

import com.dandl.ftm.exception.BusinessErrorEnum;
import com.dandl.ftm.exception.BusinessException;
import com.dandl.ftm.pojo.dto.ParseJsonFoodDto;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.json.JSONObject;

import java.io.*;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.UUID;

import com.dandl.ftm.constant.BaiduConstant;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
public class BaiduUtil {

    public static String getFileContentAsBase64(String url) throws IOException {
        try (InputStream in = new URL(url).openStream()) {
            byte[] b = in.readAllBytes();
            String base64 = Base64.getEncoder().encodeToString(b);
            log.info("文件 {} 转换为 Base64 编码成功", url);
            return base64;
        }
    }

    public static String saveEncodeToFile(String EncodeResult, HttpServletRequest request) throws IOException {
        Long fridgeId = JwtUtil.getFridgeIdForSQL(request);

        String uuid = UUID.randomUUID().toString();
        // 修改路径分隔符为Linux格式，并使用新的基础路径
        String textpath = BaiduConstant.ENCODE_TXT_PATH + fridgeId + "/" + uuid + ".txt";

        // 确保目录存在
        File file = new File(textpath);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        // 写入文件
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(EncodeResult);
        }

        log.info("编码结果已保存到文件: {}", textpath);
        return textpath;
    }

    /**
     * 从指定文件中读取编码结果
     *
     * @param filePath 完整文件路径
     * @return Base64编码内容
     * @throws IOException
     */
    public static String readEncodeFromFile(String filePath) throws IOException {
        File inputFile = new File(filePath);

        // 检查文件是否存在
        if (!inputFile.exists()) {
            throw new FileNotFoundException("文件不存在: " + inputFile.getAbsolutePath());
        }

        // 使用Files类一次性读取所有内容（适用于大文件）
        return new String(Files.readAllBytes(Paths.get(filePath)));
    }

    public static String submitRequest(String encodeResult, String question) throws IOException {

        MediaType mediaType = MediaType.parse("application/json");
        RequestBody body = RequestBody.create(mediaType, "{\"image\":\"" + encodeResult + "\",\"question\":\"" + question + "\"}");
        Request request = new Request.Builder()
                .url(BaiduConstant.REQUEST_URL + BaiduConstant.TOKEN)
                .method("POST", body)
                .addHeader("Content-Type", "application/json")
                .build();
        Response response = BaiduConstant.HTTP_CLIENT.newCall(request).execute();
        String responseBody = response.body().string();
        JSONObject jsonObject = new JSONObject(responseBody);
        JSONObject result = jsonObject.getJSONObject("result");
        log.info("提交请求成功，task_id: {}", result.getString("task_id"));
        return result.getString("task_id");
    }


    public static String getResult(String taskId) throws IOException, InterruptedException {
        MediaType mediaType = MediaType.parse("application/json");


        for (int retryCount = 0; retryCount < BaiduConstant.MAX_RETRIES; retryCount++) {
            RequestBody body = RequestBody.create(mediaType, "{\"task_id\":\"" + taskId + "\"}");
            Request request = new Request.Builder()
                    .url(BaiduConstant.RESPONSE_URL + BaiduConstant.TOKEN)
                    .method("POST", body)
                    .addHeader("Content-Type", "application/json")
                    .build();

            try (Response response = BaiduConstant.HTTP_CLIENT.newCall(request).execute()) {
                String responseBody = response.body().string();

                log.info("第 {} 次请求响应: {}", retryCount + 1, responseBody);
                JSONObject jsonObject = new JSONObject(responseBody);
                JSONObject result = jsonObject.getJSONObject("result");

                int retCode = result.getInt("ret_code");
                String retMsg = result.getString("ret_msg");

                // 判断处理状态
                if (retCode == 0 && "success".equals(retMsg)) {
                    // 处理成功，返回描述信息
                    String description = result.getString("description");
                    log.info("处理成功");
                    return description;
                } else if (retCode == 1 && "processing".equals(retMsg)) {
                    // 仍在处理中，等待后重试
                    if (retryCount < BaiduConstant.MAX_RETRIES - 1) {
                        log.info("结果处理中，等待 {} 毫秒后重试...", BaiduConstant.RETRY_INTERVAL);
                        Thread.sleep(BaiduConstant.RETRY_INTERVAL);
                    }
                } else {
                    // 其他错误情况
                    throw new RuntimeException("接口返回错误: ret_code=" + retCode + ", ret_msg=" + retMsg);
                }
            }
        }

        // 超过最大重试次数仍未成功
        throw new RuntimeException("获取结果超时，任务可能仍在处理中，请稍后重试");
    }


    // 解析result中的json字符串
    public static ParseJsonFoodDto parseJsonFromResult(String result) {

        String cleanedJson = result.replaceAll("```json\\s*", "").replaceAll("```\\s*$", "").trim();

        JSONObject jsonObject = new JSONObject(cleanedJson);

        String foodName = jsonObject.getString("食物名称");
        int freshness = jsonObject.getInt("新鲜度");
        String source = jsonObject.getString("来源");
        String ingredient = jsonObject.getString("成分");

        return new ParseJsonFoodDto(foodName, freshness, source, ingredient);
    }
}