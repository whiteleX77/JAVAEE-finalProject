package com.uav.service.impl;

import com.uav.common.BizException;
import com.uav.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {
    private static final Set<String> TYPES = Set.of("jpg", "jpeg", "png", "webp", "gif");

    @Value("${upload.dir}")
    private String dir;

    @Override
    public String save(MultipartFile file) {
        String name = file.getOriginalFilename();
        int dot = name == null ? -1 : name.lastIndexOf('.');
        String ext = dot < 0 ? "" : name.substring(dot + 1).toLowerCase();
        if (!TYPES.contains(ext)) {
            throw new BizException("只能上传 jpg、png、webp、gif 格式的图片");
        }
        String saved = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        try {
            Path folder = Path.of(dir);
            Files.createDirectories(folder);
            file.transferTo(folder.resolve(saved));
        } catch (IOException e) {
            throw new BizException("图片保存失败：" + e.getMessage());
        }
        return "/upload/" + saved;
    }

    @Override
    public Path load(String name) {
        if (!name.matches("[0-9a-f]{32}\\.[a-z]{3,4}")) {
            return null;
        }
        Path p = Path.of(dir, name);
        return Files.isRegularFile(p) ? p : null;
    }
}
