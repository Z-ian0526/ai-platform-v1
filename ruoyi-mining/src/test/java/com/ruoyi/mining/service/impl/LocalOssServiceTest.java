package com.ruoyi.mining.service.impl;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import com.ruoyi.mining.config.StorageProperties;

class LocalOssServiceTest
{
    @TempDir
    Path tempDir;

    @Test
    void uploadAndDownloadWithinConfiguredDirectory() throws Exception
    {
        LocalOssService service = new LocalOssService(localProperties(tempDir));
        byte[] payload = "hello mining".getBytes(StandardCharsets.UTF_8);

        service.upload("dataset/2026/06/file.txt", new ByteArrayInputStream(payload),
                payload.length, "text/plain");

        assertTrue(service.exists("dataset/2026/06/file.txt"));
        assertArrayEquals(payload, service.download("dataset/2026/06/file.txt").readAllBytes());
    }

    @Test
    void rejectsPathTraversalObjectKey() throws Exception
    {
        LocalOssService service = new LocalOssService(localProperties(tempDir.resolve("storage")));
        Path escaped = tempDir.resolve("escaped.txt");

        assertThrows(IllegalArgumentException.class, () -> service.upload("../escaped.txt",
                new ByteArrayInputStream("bad".getBytes(StandardCharsets.UTF_8)), 3, "text/plain"));

        assertFalse(Files.exists(escaped));
    }

    private StorageProperties localProperties(Path localPath)
    {
        StorageProperties properties = new StorageProperties();
        properties.setLocalPath(localPath.toString());
        return properties;
    }
}
