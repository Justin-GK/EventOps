package com.justin.eventops.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

public final class FileStorageUtil {
    private static final Path BASE_UPLOAD_DIR = Paths.get("uploads");

    private FileStorageUtil() {}

    public static String saveFile(File sourceFile, String subFolder) throws IOException {
        Path targetDir = BASE_UPLOAD_DIR.resolve(subFolder);
        Files.createDirectories(targetDir);

        String originalName = sourceFile.getName().replaceAll("[^a-zA-Z0-9._-]", "_");
        String storedName = UUID.randomUUID() + "_" + originalName;
        Path targetFile = targetDir.resolve(storedName);
        Files.copy(sourceFile.toPath(), targetFile, StandardCopyOption.REPLACE_EXISTING);
        return targetFile.toString().replace('\\', '/');
    }
}