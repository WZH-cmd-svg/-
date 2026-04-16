package com.example.demo.util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/**
 * 缩略图生成工具类
 */
public class ThumbnailUtil {
    
    /**
     * 默认缩略图宽度
     */
    private static final int DEFAULT_THUMBNAIL_WIDTH = 200;
    
    /**
     * 默认缩略图高度
     */
    private static final int DEFAULT_THUMBNAIL_HEIGHT = 200;
    
    /**
     * 生成缩略图
     * @param sourceFile 原图文件
     * @param targetPath 缩略图保存路径
     * @return 是否成功
     */
    public static boolean generateThumbnail(File sourceFile, String targetPath) {
        try {
            return generateThumbnail(sourceFile, targetPath, 
                                   DEFAULT_THUMBNAIL_WIDTH, DEFAULT_THUMBNAIL_HEIGHT);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 生成指定尺寸的缩略图
     * @param sourceFile 原图文件
     * @param targetPath 缩略图保存路径
     * @param width 缩略图宽度
     * @param height 缩略图高度
     * @return 是否成功
     */
    public static boolean generateThumbnail(File sourceFile, String targetPath, 
                                           int width, int height) {
        try {
            // 读取原图
            BufferedImage originalImage = ImageIO.read(sourceFile);
            if (originalImage == null) {
                System.err.println("无法读取图片文件：" + sourceFile.getAbsolutePath());
                return false;
            }
            
            // 计算缩放比例（保持宽高比）
            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();
            
            double scale = Math.min((double) width / originalWidth, 
                                   (double) height / originalHeight);
            
            int newWidth = (int) (originalWidth * scale);
            int newHeight = (int) (originalHeight * scale);
            
            // 创建缩略图
            BufferedImage thumbnail = new BufferedImage(width, height, 
                                                       BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = thumbnail.createGraphics();
            
            // 设置渲染质量
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, 
                                RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, 
                                RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                                RenderingHints.VALUE_ANTIALIAS_ON);
            
            // 填充白色背景
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, width, height);
            
            // 居中绘制缩放后的图片
            int x = (width - newWidth) / 2;
            int y = (height - newHeight) / 2;
            g2d.drawImage(originalImage, x, y, newWidth, newHeight, null);
            g2d.dispose();
            
            // 保存缩略图
            File targetFile = new File(targetPath);
            File parentDir = targetFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            String formatName = getFormatName(targetPath);
            boolean result = ImageIO.write(thumbnail, formatName, targetFile);
            
            System.out.println("✓ 缩略图生成成功：" + targetPath);
            return result;
            
        } catch (IOException e) {
            System.err.println("生成缩略图失败：" + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * 从文件路径获取图片格式名称
     */
    private static String getFormatName(String filePath) {
        if (filePath == null) {
            return "jpg";
        }
        String lower = filePath.toLowerCase();
        if (lower.endsWith(".png")) {
            return "png";
        } else if (lower.endsWith(".gif")) {
            return "gif";
        } else {
            return "jpg";
        }
    }
}
