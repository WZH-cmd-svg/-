package com.example.demo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * 文件上传配置
 */
@Configuration
public class FileUploadConfig implements WebMvcConfigurer {
    
    @Value("${file.upload.path:./uploads/}")
    private String uploadPath;
    
    /**
     * 配置静态资源映射，使上传的图片可以被访问
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射上传文件目录
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + getAbsoluteUploadPath() + "/");
        
        // 保留原有的静态资源配置
        registry.addResourceHandler("/css/**", "/js/**", "/images/**")
                .addResourceLocations("classpath:/static/css/", 
                                     "classpath:/static/js/", 
                                     "classpath:/static/images/");
    }
    
    /**
     * 获取绝对上传路径
     */
    private String getAbsoluteUploadPath() {
        File file = new File(uploadPath);
        if (!file.isAbsolute()) {
            file = new File(System.getProperty("user.dir"), uploadPath);
        }
        String path = file.getAbsolutePath();
        // 确保路径以/结尾
        if (!path.endsWith("/") && !path.endsWith("\\")) {
            path += File.separator;
        }
        return path;
    }
}
