package com.example.demo.util;

import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 文件上传工具类
 */
public class FileUploadUtil {
    
    /**
     * 允许的 MIME 类型
     */
    private static final String[] ALLOWED_MIME_TYPES = {
        "image/jpeg", "image/jpg", "image/png", "image/gif"
    };
    
    /**
     * 允许的文件扩展名
     */
    private static final String[] ALLOWED_EXTENSIONS = {
        "jpg", "jpeg", "png", "gif"
    };
    
    /**
     * 最大文件大小 (5MB)
     */
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    
    /**
     * 验证文件是否合法
     * @param file 上传的文件
     * @return 验证结果
     */
    public static ValidationResult validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return new ValidationResult(false, "文件不能为空");
        }
        
        // 检查文件大小
        if (file.getSize() > MAX_FILE_SIZE) {
            return new ValidationResult(false, "文件大小不能超过 5MB");
        }
        
        // 检查文件类型
        String mimeType = file.getContentType();
        if (!isAllowedMimeType(mimeType)) {
            return new ValidationResult(false, "只允许上传图片文件 (jpg, jpeg, png, gif)");
        }
        
        // 检查文件扩展名
        String originalFilename = file.getOriginalFilename();
        if (!isAllowedExtension(originalFilename)) {
            return new ValidationResult(false, "文件格式不正确");
        }
        
        return new ValidationResult(true, "验证通过");
    }
    
    /**
     * 生成唯一的文件名
     * @param originalFilename 原始文件名
     * @return 唯一文件名
     */
    public static String generateUniqueFilename(String originalFilename) {
        String extension = getFileExtension(originalFilename);
        return UUID.randomUUID().toString().replace("-", "") + "." + extension;
    }
    
    /**
     * 获取文件扩展名
     * @param filename 文件名
     * @return 扩展名
     */
    public static String getFileExtension(String filename) {
        if (StringUtils.isEmpty(filename)) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf(".");
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1).toLowerCase();
    }
    
    /**
     * 检查 MIME 类型是否允许
     */
    private static boolean isAllowedMimeType(String mimeType) {
        if (StringUtils.isEmpty(mimeType)) {
            return false;
        }
        for (String allowed : ALLOWED_MIME_TYPES) {
            if (allowed.equalsIgnoreCase(mimeType)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 检查文件扩展名是否允许
     */
    private static boolean isAllowedExtension(String filename) {
        if (StringUtils.isEmpty(filename)) {
            return false;
        }
        String extension = getFileExtension(filename);
        for (String allowed : ALLOWED_EXTENSIONS) {
            if (allowed.equalsIgnoreCase(extension)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 保存文件
     * @param file 上传的文件
     * @param destDir 目标目录
     * @return 保存后的文件名
     * @throws IOException IO 异常
     */
    public static String saveFile(MultipartFile file, String destDir) throws IOException {
        // 创建目标目录
        Path destPath = Paths.get(destDir);
        if (!Files.exists(destPath)) {
            Files.createDirectories(destPath);
        }
        
        // 生成唯一文件名
        String uniqueFilename = generateUniqueFilename(file.getOriginalFilename());
        
        // 保存文件
        Files.copy(file.getInputStream(), destPath.resolve(uniqueFilename));
        
        return uniqueFilename;
    }
    
    /**
     * 验证结果类
     */
    public static class ValidationResult {
        private boolean success;
        private String message;
        
        public ValidationResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
        
        public boolean isSuccess() {
            return success;
        }
        
        public String getMessage() {
            return message;
        }
    }
}
