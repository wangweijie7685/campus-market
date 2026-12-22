package com.campus.market.controller;

import com.campus.market.annotation.OpLog;
import com.campus.market.dto.ApiResponse;
import com.campus.market.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** 图片上传：保存到本地上传目录，返回可访问的 /uploads/xxx 地址 */
@RestController
@RequestMapping("/api/upload")
public class UploadController {
    private static final Set<String> ALLOWED = Set.of("jpg", "jpeg", "png", "gif", "webp");

    @Value("${app.upload.dir:uploads/}")
    private String uploadDir;

    @PostMapping("/image")
    @OpLog(module = "商品", action = "上传图片")
    public ApiResponse<?> uploadImage(@RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) throw new BusinessException("请选择要上传的图片");
        String contentType = file.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/"))
            throw new BusinessException("只能上传图片文件");
        if (file.getSize() > 5 * 1024 * 1024) throw new BusinessException("图片大小不能超过 5MB");

        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String ext = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0) ext = original.substring(dot + 1).toLowerCase(Locale.ROOT);
        if (!ALLOWED.contains(ext)) {
            ext = switch (contentType.toLowerCase(Locale.ROOT)) {
                case "image/png" -> "png";
                case "image/gif" -> "gif";
                case "image/webp" -> "webp";
                default -> "jpg";
            };
        }
        String filename = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(dir);
        file.transferTo(dir.resolve(filename).toFile());
        return ApiResponse.ok(Map.of("url", "/uploads/" + filename));
    }
}
