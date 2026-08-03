package com.ruoyi.mining.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "platform.storage")
public class StorageProperties
{
    private String type = "local";
    private String endpoint = "http://127.0.0.1:9000";
    private String bucket = "mining-platform";
    private String accessKey = "";
    private String secretKey = "";
    private String localPath = "";
    private boolean minioAutoStart = true;
    private String minioContainerName = "mining-minio";
    private String minioDataDir = "D:/minio-data";
    private int minioConsolePort = 9001;
    private int minioStartTimeoutSeconds = 60;

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getEndpoint() { return endpoint; }
    public void setEndpoint(String endpoint) { this.endpoint = endpoint; }
    public String getBucket() { return bucket; }
    public void setBucket(String bucket) { this.bucket = bucket; }
    public String getAccessKey() { return accessKey; }
    public void setAccessKey(String accessKey) { this.accessKey = accessKey; }
    public String getSecretKey() { return secretKey; }
    public void setSecretKey(String secretKey) { this.secretKey = secretKey; }
    public String getLocalPath() { return localPath; }
    public void setLocalPath(String localPath) { this.localPath = localPath; }
    public boolean isMinioAutoStart() { return minioAutoStart; }
    public void setMinioAutoStart(boolean minioAutoStart) { this.minioAutoStart = minioAutoStart; }
    public String getMinioContainerName() { return minioContainerName; }
    public void setMinioContainerName(String minioContainerName) { this.minioContainerName = minioContainerName; }
    public String getMinioDataDir() { return minioDataDir; }
    public void setMinioDataDir(String minioDataDir) { this.minioDataDir = minioDataDir; }
    public int getMinioConsolePort() { return minioConsolePort; }
    public void setMinioConsolePort(int minioConsolePort) { this.minioConsolePort = minioConsolePort; }
    public int getMinioStartTimeoutSeconds() { return minioStartTimeoutSeconds; }
    public void setMinioStartTimeoutSeconds(int minioStartTimeoutSeconds) { this.minioStartTimeoutSeconds = minioStartTimeoutSeconds; }

    public boolean isMinioAvailable()
    {
        return "minio".equals(type)
                && accessKey != null && !accessKey.isEmpty()
                && secretKey != null && !secretKey.isEmpty()
                && endpoint != null && !endpoint.isEmpty();
    }
}
