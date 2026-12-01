package com.uav.controller;

import com.uav.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.nio.file.Path;

@Controller
public class FileController {
    @Autowired
    private FileService files;

    @GetMapping("/upload/{name:.+}")
    public ResponseEntity<Resource> get(@PathVariable("name") String name) {
        Path p = files.load(name);
        if (p == null) {
            return ResponseEntity.notFound().build();
        }
        Resource r = new FileSystemResource(p);
        MediaType type = MediaTypeFactory.getMediaType(r).orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok().contentType(type).body(r);
    }
}
