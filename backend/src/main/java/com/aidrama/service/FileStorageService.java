package com.aidrama.service;

import com.aidrama.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED = Set.of("png", "jpg", "jpeg", "gif", "webp");

    private final Path directory;

    public FileStorageService(@Value("${app.upload-dir}") String uploadDir) {
        this.directory = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "请选择要上传的图片");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "图片不能超过 5MB");
        }
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String ext = name.contains(".") ? name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
        if (!ALLOWED.contains(ext)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "仅支持 png / jpg / jpeg / gif / webp 图片");
        }
        try {
            Files.createDirectories(directory);
            String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            Path target = directory.resolve(fileName).normalize();
            if (!target.startsWith(directory)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "非法文件名");
            }
            file.transferTo(target.toFile());
            return "/uploads/" + fileName;
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "图片保存失败");
        }
    }
}
