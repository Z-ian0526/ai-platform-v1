package com.ruoyi.mining.service;

import java.io.InputStream;

public interface IOssService
{
    String upload(String objectKey, InputStream stream, long size, String contentType);

    InputStream download(String objectKey);

    void delete(String objectKey);

    String presignedUrl(String objectKey, int expirySeconds);

    boolean exists(String objectKey);
}
