package com.seth.reading.controller;

import com.seth.reading.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.UUID;

@RestController
@RequestMapping("/book")
public class BookUploadController {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @PostMapping("/uploadCover")
    public Result<String> uploadCover(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return Result.error("上传文件不能为空");
            }

            String originalFilename = file.getOriginalFilename();
            String extension = StringUtils.getFilenameExtension(originalFilename);
            extension = extension == null ? "jpg" : extension.toLowerCase(Locale.ROOT);

            if (!extension.matches("jpg|jpeg|png|webp")) {
                return Result.error("仅支持 jpg、jpeg、png、webp 格式");
            }

            // 关键：基于当前项目运行目录转绝对路径
            String projectDir = System.getProperty("user.dir");
            Path uploadBasePath = Paths.get(projectDir, uploadDir).toAbsolutePath().normalize();
            Path coverDir = uploadBasePath.resolve("book-covers");

            if (!Files.exists(coverDir)) {
                Files.createDirectories(coverDir);
            }

            String fileName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
            Path targetPath = coverDir.resolve(fileName);

            file.transferTo(targetPath.toFile());

            String relativeUrl = "/uploads/book-covers/" + fileName;
            return Result.success("上传成功", relativeUrl);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传失败：" + e.getMessage());
        }
    }
}