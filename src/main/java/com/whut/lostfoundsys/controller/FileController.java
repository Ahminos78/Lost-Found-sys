package com.whut.lostfoundsys.controller;

import com.whut.lostfoundsys.common.exception.AppException;
import com.whut.lostfoundsys.common.result.ApiResult;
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

/**
 * 文件上传控制器
 * 支持物品图片和认领证明材料上传
 */
@RestController
@RequestMapping("/api/files")
public class FileController {

    private static final Logger log = LoggerFactory.getLogger(FileController.class);

    /** 允许的图片 MIME 类型（含 Mac 常见变体） */
    private static final Set<String> ALLOWED_MIME = Set.of(
            "image/jpeg", "image/jpg", "image/pjpeg",
            "image/png", "image/x-png",
            "image/gif",
            "image/webp",
            "image/bmp", "image/x-bmp",
            "image/heic", "image/heif"         // Mac/iPhone 照片
    );

    /** 允许的扩展名（MIME检测失败时的兜底） */
    private static final Set<String> ALLOWED_EXT = Set.of(
            ".jpg", ".jpeg", ".png", ".gif", ".webp", ".bmp", ".heic", ".heif"
    );

    /** 单文件最大 5MB */
    private static final long MAX_SIZE = 5 * 1024 * 1024;

    private final String uploadDir;

    public FileController(@Value("${file.upload-dir:./uploads}") String uploadDir) {
        this.uploadDir = uploadDir;
        // 确保上传目录存在
        try {
            Files.createDirectories(Paths.get(uploadDir));
        } catch (IOException e) {
            log.error("无法创建上传目录: {}", uploadDir, e);
        }
    }

    /**
     * 上传单个图片
     */
    @PostMapping("/upload")
    public ApiResult<Map<String, String>> upload(@RequestParam("file") MultipartFile file) {
        validate(file);
        String url = save(file);
        Map<String, String> result = new HashMap<>();
        result.put("url", url);
        result.put("filename", file.getOriginalFilename());
        return ApiResult.ok("上传成功", result);
    }

    /**
     * 批量上传图片（最多9张）
     */
    @PostMapping("/upload/batch")
    public ApiResult<List<Map<String, String>>> uploadBatch(@RequestParam("files") List<MultipartFile> files) {
        if (files.size() > 9) {
            throw new AppException("最多同时上传9张图片");
        }
        List<Map<String, String>> results = new ArrayList<>();
        for (MultipartFile file : files) {
            validate(file);
            String url = save(file);
            Map<String, String> item = new HashMap<>();
            item.put("url", url);
            item.put("filename", file.getOriginalFilename());
            results.add(item);
        }
        return ApiResult.ok("上传成功", results);
    }

    /**
     * 校验文件类型和大小
     * Mac 系统可能发来 image/jpg、image/pjpeg 等变体 MIME，
     * 当 MIME 不在白名单时，兜底通过文件扩展名判断
     */
    private void validate(MultipartFile file) {
        if (file.isEmpty()) {
            throw new AppException("请选择要上传的文件");
        }
        if (file.getSize() > MAX_SIZE) {
            throw new AppException("文件大小不能超过5MB");
        }

        String contentType = file.getContentType();
        // 优先 MIME 校验
        if (contentType != null && ALLOWED_MIME.contains(contentType)) {
            return;
        }

        // MIME 不匹配时，兜底通过扩展名判断
        String originalName = file.getOriginalFilename();
        if (originalName != null && originalName.contains(".")) {
            String ext = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
            if (ALLOWED_EXT.contains(ext)) {
                return;
            }
        }

        throw new AppException("仅支持 JPG、PNG、GIF、WebP、BMP、HEIC 格式的图片");
    }

    /**
     * 保存文件到本地
     */
    private String save(MultipartFile file) {
        try {
            // 生成唯一文件名：UUID + 原始扩展名
            String originalName = file.getOriginalFilename();
            String extension = "";
            if (originalName != null && originalName.contains(".")) {
                extension = originalName.substring(originalName.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + extension;

            // 按日期分目录存储
            String dateDir = java.time.LocalDate.now().toString();
            Path dirPath = Paths.get(uploadDir, dateDir);
            Files.createDirectories(dirPath);

            // 保存文件
            Path filePath = dirPath.resolve(filename);
            file.transferTo(filePath.toFile());

            // 返回访问URL
            String url = "/uploads/" + dateDir + "/" + filename;
            log.info("文件上传成功: {} -> {}", originalName, url);
            return url;

        } catch (IOException e) {
            log.error("文件保存失败", e);
            throw new AppException("文件保存失败，请稍后重试");
        }
    }
}
