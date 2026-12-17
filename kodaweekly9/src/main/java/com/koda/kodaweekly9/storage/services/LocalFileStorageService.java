package com.koda.kodaweekly9.storage.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import com.koda.kodaweekly9.storage.config.FileStorageProperties;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class LocalFileStorageService implements FileStorageService {
    private final Path rootDirectory;

    public LocalFileStorageService(FileStorageProperties properties) {
        this.rootDirectory = Path.of(properties.rootDirectory()).toAbsolutePath().normalize();
    }

    @Override
    public void initialize() throws IOException {
        Files.createDirectories(rootDirectory);
        if(!Files.isDirectory(rootDirectory)){
            throw new IOException("storage location is not a directory");
        }
        
        Path probe = Files.createTempFile(rootDirectory, ".storage-check-", "temp");

        Files.delete(probe);
        log.info("local file storage initialize");
    }

    private Path resolvePath(UUID fileId) {
        Path target = rootDirectory.resolve(fileId.toString()).normalize();

        if (!target.startsWith(rootDirectory)){
            throw new IllegalStateException("Invalid storage path");
        }

        return target;
    }

    @Override
    public void store(UUID fileId, Path validatedFile) throws IOException {
        Path target = resolvePath(fileId);

        Path temporary = Files.createTempFile(rootDirectory, ".pending-", ".tmp");

        try {
            Files.copy(validatedFile, temporary, StandardCopyOption.REPLACE_EXISTING);

            Files.move(temporary, target);
        } finally {
            try {
                Files.deleteIfExists(temporary);
            } catch (IOException cleanupError) {
                log.warn("Unable to clean temporary storage file", cleanupError);
            }
        }
    }

    @Override
    public Resource load(UUID fileId) throws IOException {
        Path target = resolvePath(fileId);
        if (!Files.isRegularFile(target, LinkOption.NOFOLLOW_LINKS) || !Files.isReadable(target))
            throw new IOException("stored file is unavailable");
        return new FileSystemResource(target);
    }

    @Override
    public void delete(UUID fileId) throws IOException {
        Files.deleteIfExists(resolvePath(fileId));
    }
    
}
