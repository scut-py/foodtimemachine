package com.dandl.ftm.service;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.*;
import com.dandl.ftm.constant.AliOssConstant;
import com.dandl.ftm.exception.BusinessErrorEnum;
import com.dandl.ftm.exception.BusinessException;
import com.dandl.ftm.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OSSService {

    private final OSS ossClient;

    public String uploadFile(MultipartFile file, String folder) throws IOException {
        String originalFileName = file.getOriginalFilename();
        String fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
        String fileName = folder + "/" + UUID.randomUUID() + fileExtension;

        try (InputStream inputStream = file.getInputStream()) {
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    AliOssConstant.BUCKET_NAME,
                    fileName,
                    inputStream
            );
            ossClient.putObject(putObjectRequest);

            return AliOssConstant.URL_PREFIX + fileName;
        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage());
            throw new RuntimeException("文件上传失败", e);
        }
    }



    public  boolean isAllowedFileType(String fileExtension) {
        String[] allowedExtensions = {".jpg", ".jpeg", ".png", ".gif", ".pdf", ".doc", ".docx", ".txt",".webp"};
        for (String ext : allowedExtensions) {
            if (ext.equals(fileExtension)) {
                return true;
            }
        }
        return false;
    }


    public  String ossUploadFile(MultipartFile file, HttpServletRequest request) {

        Long fridgeId = JwtUtil.getFridgeIdForSQL(request);
        String folder=fridgeId.toString();
        try {
            if (file.isEmpty()) {
                throw new BusinessException(BusinessErrorEnum.IMAGE_CANNOT_BE_EMPTY);
            }

            // 验证文件类型
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
            if (!isAllowedFileType(fileExtension)) {
                throw new BusinessException(BusinessErrorEnum.IMAGE_FORMAT_ERROR);
            }

            String fileUrl = uploadFile(file, folder);


            return fileUrl;

        } catch (IOException e) {
            throw new BusinessException(BusinessErrorEnum.IMAGE_UPLOAD_FAILED);
        }
    }

}