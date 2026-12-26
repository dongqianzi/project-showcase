package com.example.homework.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;

final class StoredUpload {
    final String name;
    final String path;

    StoredUpload(String root, String folder, MultipartFile file) throws IOException {
        name = displayName(file.getOriginalFilename());
        Path dir = Files.createDirectories(Paths.get(root, folder).toAbsolutePath().normalize());
        Path target = dir.resolve(UUID.randomUUID().toString());
        file.transferTo(target.toFile());
        path = target.toString();
    }

    static String displayName(String input) {
        String value = input == null ? "" : input.replace('\\', '/');
        value = value.substring(value.lastIndexOf('/') + 1).replaceAll("\\p{Cntrl}", "").trim();
        if (value.isEmpty() || value.equals(".") || value.equals("..")) return "attachment";
        return value.substring(0, Math.min(value.length(), 150));
    }
}
