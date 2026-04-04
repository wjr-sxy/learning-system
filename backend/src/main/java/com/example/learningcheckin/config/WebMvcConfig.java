package com.example.learningcheckin.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.PostConstruct;
import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @PostConstruct
    public void init() {
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        System.out.println("WebMvcConfig initialized. Upload directory: " + uploadPath);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Map /uploads/** to the local file system directory
        // 支持日期子目录结构：/uploads/20241231/file.jpg
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        String absolutePath = uploadPath.toString();

        // 将 Windows 反斜杠替换为正斜杠
        absolutePath = absolutePath.replace("\\", "/");

        // 确保路径以/结尾
        if (!absolutePath.endsWith("/")) {
            absolutePath += "/";
        }

        System.out.println("Registering resource handler: /uploads/** -> file:" + absolutePath);

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + absolutePath)
                .setCachePeriod(3600);
    }
}

