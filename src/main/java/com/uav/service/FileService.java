package com.uav.service;

import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;

public interface FileService {
    String save(MultipartFile file);

    Path load(String name);
}
