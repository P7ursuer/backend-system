package com.backend.backend_system.service;

import com.backend.backend_system.common.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.UUID;

/**
 * 本地文件存储：楼层平面图等静态资源，保存到 app.upload-dir，通过 /files/** 对外访问。
 */
@Service
public class FileStorageService {

    private static final long MAX_PLAN_IMAGE_BYTES = 2 * 1024 * 1024L;

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    public String savePlanImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的平面图");
        }
        if (file.getSize() > MAX_PLAN_IMAGE_BYTES) {
            throw new BusinessException("平面图不能超过 2MB");
        }
        String original = StringUtils.hasText(file.getOriginalFilename()) ? file.getOriginalFilename() : "plan.png";
        String ext = original.contains(".")
                ? original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT)
                : "png";
        if (!ext.equals("png") && !ext.equals("jpg") && !ext.equals("jpeg")) {
            throw new BusinessException("平面图仅支持 png / jpg");
        }
        String filename = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        try {
            Path dir = Paths.get(uploadDir, "plan").toAbsolutePath().normalize();
            Files.createDirectories(dir);
            file.transferTo(dir.resolve(filename).toFile());
            return "/files/plan/" + filename;
        } catch (IOException e) {
            throw new BusinessException("平面图保存失败：" + e.getMessage());
        }
    }

    public String uploadDir() {
        return uploadDir;
    }
}
