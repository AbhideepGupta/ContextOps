
package com.contextops.backend.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path storageLocation;

    public FileStorageService(
            @Value("${app.storage.location:uploads}") String location
    ) {
        this.storageLocation = Paths.get(location)
                .toAbsolutePath()
                .normalize();
    }

    public String storeFile(MultipartFile file) throws IOException {

        Files.createDirectories(storageLocation);

        String originalFilename = file.getOriginalFilename();

        String extension = "";

        if (originalFilename != null &&
                originalFilename.contains(".")) {
            extension = originalFilename.substring(
                    originalFilename.lastIndexOf(".")
            ).toLowerCase();
        }

        String storedFilename = UUID.randomUUID() + extension;

        Path targetLocation = storageLocation.resolve(storedFilename)
                .normalize();

        if (!targetLocation.startsWith(storageLocation)) {
            throw new IOException("Invalid file path");
        }

        Files.copy(
                file.getInputStream(),
                targetLocation,
                StandardCopyOption.REPLACE_EXISTING
        );

        return storedFilename;
    }

    public void deleteFile(String filename) throws IOException {

        Path filePath = storageLocation.resolve(filename)
                .normalize();

        if (!filePath.startsWith(storageLocation)) {
            throw new IOException("Invalid file path");
        }

        Files.deleteIfExists(filePath);
    }
    public Path loadFile(String filename) throws IOException {

        Path filePath = storageLocation.resolve(filename)
                .normalize();

        if (!filePath.startsWith(storageLocation)) {
            throw new IOException("Invalid file path");
        }

        if (!Files.isRegularFile(filePath)) {
            throw new IOException("File not found");
        }

        return filePath;
    }
}
