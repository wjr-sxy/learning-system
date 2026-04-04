package com.example.learningcheckin.controller;

import com.example.learningcheckin.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@RestController
@RequestMapping("/api/file")
@CrossOrigin
public class FileController {

    private static final Logger logger = LoggerFactory.getLogger(FileController.class);
    
    // 允许的文件类型白名单
    private static final Set<String> ALLOWED_CONTENT_TYPES = new HashSet<>(Arrays.asList(
        "image/jpeg", "image/jpg", "image/png", "image/gif", "image/webp",
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-excel",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "text/plain"
    ));
    
    // 允许的文件扩展名白名单
    private static final Set<String> ALLOWED_EXTENSIONS = new HashSet<>(Arrays.asList(
        ".jpg", ".jpeg", ".png", ".gif", ".webp",
        ".pdf",
        ".doc", ".docx",
        ".xls", ".xlsx",
        ".txt"
    ));
    
    // 最大文件大小：10MB
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @PostMapping("/upload")
    public Result<String> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error(400, "文件为空");
        }

        try {
            // 1. 验证文件大小
            if (file.getSize() > MAX_FILE_SIZE) {
                logger.warn("文件上传失败：文件过大 {} bytes", file.getSize());
                return Result.error(400, "文件大小不能超过10MB");
            }
            
            // 2. 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
                logger.warn("文件上传失败：不支持的文件类型 {}", contentType);
                return Result.error(400, "不支持的文件类型");
            }
            
            // 3. 验证文件名和扩展名
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null || originalFilename.isEmpty()) {
                return Result.error(400, "文件名无效");
            }
            
            // 防止目录遍历攻击
            if (originalFilename.contains("..") || originalFilename.contains("/") || originalFilename.contains("\\")) {
                logger.warn("文件上传失败：非法文件名 {}", originalFilename);
                return Result.error(400, "文件名包含非法字符");
            }
            
            // 验证扩展名
            String extension = "";
            int lastDotIndex = originalFilename.lastIndexOf(".");
            if (lastDotIndex > 0) {
                extension = originalFilename.substring(lastDotIndex).toLowerCase();
            }
            
            if (!ALLOWED_EXTENSIONS.contains(extension)) {
                logger.warn("文件上传失败：不支持的文件扩展名 {}", extension);
                return Result.error(400, "不支持的文件格式");
            }

            // 4. 创建上传目录（使用日期分隔，避免单目录文件过多）
            String dateDir = new java.text.SimpleDateFormat("yyyyMMdd").format(new Date());
            File directory = new File(uploadDir + File.separator + dateDir);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // 5. 生成唯一文件名
            String newFilename = UUID.randomUUID().toString() + extension;

            // 6. 保存文件
            Path path = Paths.get(directory.getAbsolutePath() + File.separator + newFilename);
            Files.write(path, file.getBytes());
            
            logger.info("文件上传成功：{}/{}", dateDir, newFilename);

            // 7. 返回URL
            return Result.success("/uploads/" + dateDir + "/" + newFilename);

        } catch (IOException e) {
            logger.error("文件上传失败", e);
            return Result.error(500, "文件上传失败，请稍后重试");
        }
    }
}
