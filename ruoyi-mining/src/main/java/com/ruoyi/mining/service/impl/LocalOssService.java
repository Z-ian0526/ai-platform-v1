package com.ruoyi.mining.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.mining.config.StorageProperties;
import com.ruoyi.mining.service.IOssService;

public class LocalOssService implements IOssService
{
    private static final Logger log = LoggerFactory.getLogger(LocalOssService.class);

    private final Path baseDir;

    public LocalOssService(StorageProperties properties)
    {
        String basePath = properties.getLocalPath();
        if (basePath == null || basePath.trim().isEmpty())
        {
            basePath = Paths.get(System.getProperty("user.dir"), "upload", "mining").toString();
        }
        this.baseDir = Paths.get(basePath).toAbsolutePath().normalize();
        try
        {
            Files.createDirectories(this.baseDir);
        }
        catch (IOException e)
        {
            throw new RuntimeException("Failed to initialize local storage directory: " + e.getMessage(), e);
        }
        log.info("Local storage base dir: {}", this.baseDir);
    }

    @Override
    public String upload(String objectKey, InputStream stream, long size, String contentType)
    {
        Path target = resolveObjectPath(objectKey);
        try
        {
            Files.createDirectories(target.getParent());
            long total = Files.copy(stream, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            log.info("Saved local file: {} ({} bytes)", target, total);
            return objectKey;
        }
        catch (IOException e)
        {
            throw new RuntimeException("Local storage upload failed: " + e.getMessage(), e);
        }
    }

    @Override
    public InputStream download(String objectKey)
    {
        Path target = resolveObjectPath(objectKey);
        if (!Files.exists(target))
        {
            throw new RuntimeException("File not found: " + objectKey);
        }
        try
        {
            return Files.newInputStream(target);
        }
        catch (IOException e)
        {
            throw new RuntimeException("Local storage download failed: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String objectKey)
    {
        Path target = resolveObjectPath(objectKey);
        try
        {
            if (Files.deleteIfExists(target))
            {
                log.info("Deleted local file: {}", target);
            }
        }
        catch (IOException e)
        {
            throw new RuntimeException("Local storage delete failed: " + e.getMessage(), e);
        }
    }

    @Override
    public String presignedUrl(String objectKey, int expirySeconds)
    {
        return null;
    }

    @Override
    public boolean exists(String objectKey)
    {
        return Files.exists(resolveObjectPath(objectKey));
    }

    private Path resolveObjectPath(String objectKey)
    {
        if (objectKey == null || objectKey.trim().isEmpty())
        {
            throw new IllegalArgumentException("Object key must not be empty");
        }

        // Object keys come from business code, but normalize anyway to prevent path traversal.
        Path target = baseDir.resolve(objectKey).normalize();
        if (!target.startsWith(baseDir))
        {
            throw new IllegalArgumentException("Invalid object key: " + objectKey);
        }
        return target;
    }
}
