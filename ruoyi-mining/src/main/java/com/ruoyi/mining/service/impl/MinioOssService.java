package com.ruoyi.mining.service.impl;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.http.Method;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.mining.config.StorageProperties;
import com.ruoyi.mining.service.IOssService;

public class MinioOssService implements IOssService
{
    private static final Logger log = LoggerFactory.getLogger(MinioOssService.class);

    private final MinioClient client;
    private final StorageProperties properties;

    public MinioOssService(StorageProperties properties)
    {
        this.properties = properties;
        this.client = MinioClient.builder()
                .endpoint(properties.getEndpoint())
                .credentials(properties.getAccessKey(), properties.getSecretKey())
                .build();
        ensureBucketExists();
    }

    private void ensureBucketExists()
    {
        try
        {
            String bucket = properties.getBucket();
            boolean exists = client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!exists)
            {
                client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                log.info("Created bucket: {}", bucket);
            }
        }
        catch (Exception e)
        {
            log.warn("Failed to ensure MinIO bucket: {}", e.getMessage());
        }
    }

    @Override
    public String upload(String objectKey, InputStream stream, long size, String contentType)
    {
        try
        {
            client.putObject(PutObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .stream(stream, size, -1)
                    .contentType(contentType)
                    .build());
            return objectKey;
        }
        catch (Exception e)
        {
            throw new RuntimeException("MinIO upload failed: " + e.getMessage(), e);
        }
    }

    @Override
    public InputStream download(String objectKey)
    {
        try
        {
            return client.getObject(GetObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .build());
        }
        catch (Exception e)
        {
            throw new RuntimeException("MinIO download failed: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String objectKey)
    {
        try
        {
            client.removeObject(RemoveObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .build());
        }
        catch (Exception e)
        {
            throw new RuntimeException("MinIO delete failed: " + e.getMessage(), e);
        }
    }

    @Override
    public String presignedUrl(String objectKey, int expirySeconds)
    {
        try
        {
            return client.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .method(Method.GET)
                    .expiry(expirySeconds, TimeUnit.SECONDS)
                    .build());
        }
        catch (Exception e)
        {
            throw new RuntimeException("MinIO presigned URL failed: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean exists(String objectKey)
    {
        try
        {
            client.statObject(StatObjectArgs.builder()
                    .bucket(properties.getBucket())
                    .object(objectKey)
                    .build());
            return true;
        }
        catch (Exception e)
        {
            return false;
        }
    }
}
