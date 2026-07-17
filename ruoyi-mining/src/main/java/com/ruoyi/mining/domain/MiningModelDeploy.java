package com.ruoyi.mining.domain;

import java.util.Date;
import com.ruoyi.common.core.domain.BaseEntity;

public class MiningModelDeploy extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long modelId;
    private Long versionId;
    private Long imageId;
    private String targetType;
    private String targetName;
    private String namespace;
    private String instanceId;
    private String serviceUrl;
    private String apiUrl;
    private String deployStatus;
    private String healthStatus;
    private String deployLog;
    private String failReason;
    private String containerName;
    private Integer hostPort;
    private Double cpuLimit;
    private String memoryLimit;
    private Integer gpuCount;
    private String gpuDeviceIds;
    private Date deployedTime;
    private Date stoppedTime;
    private Date lastHealthCheckTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getModelId() { return modelId; }
    public void setModelId(Long modelId) { this.modelId = modelId; }
    public Long getVersionId() { return versionId; }
    public void setVersionId(Long versionId) { this.versionId = versionId; }
    public Long getImageId() { return imageId; }
    public void setImageId(Long imageId) { this.imageId = imageId; }
    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }
    public String getTargetName() { return targetName; }
    public void setTargetName(String targetName) { this.targetName = targetName; }
    public String getNamespace() { return namespace; }
    public void setNamespace(String namespace) { this.namespace = namespace; }
    public String getInstanceId() { return instanceId; }
    public void setInstanceId(String instanceId) { this.instanceId = instanceId; }
    public String getServiceUrl() { return serviceUrl; }
    public void setServiceUrl(String serviceUrl) { this.serviceUrl = serviceUrl; }
    public String getApiUrl() { return apiUrl; }
    public void setApiUrl(String apiUrl) { this.apiUrl = apiUrl; }
    public String getDeployStatus() { return deployStatus; }
    public void setDeployStatus(String deployStatus) { this.deployStatus = deployStatus; }
    public String getHealthStatus() { return healthStatus; }
    public void setHealthStatus(String healthStatus) { this.healthStatus = healthStatus; }
    public String getDeployLog() { return deployLog; }
    public void setDeployLog(String deployLog) { this.deployLog = deployLog; }
    public String getFailReason() { return failReason; }
    public void setFailReason(String failReason) { this.failReason = failReason; }
    public String getContainerName() { return containerName; }
    public void setContainerName(String containerName) { this.containerName = containerName; }
    public Integer getHostPort() { return hostPort; }
    public void setHostPort(Integer hostPort) { this.hostPort = hostPort; }
    public Double getCpuLimit() { return cpuLimit; }
    public void setCpuLimit(Double cpuLimit) { this.cpuLimit = cpuLimit; }
    public String getMemoryLimit() { return memoryLimit; }
    public void setMemoryLimit(String memoryLimit) { this.memoryLimit = memoryLimit; }
    public Integer getGpuCount() { return gpuCount; }
    public void setGpuCount(Integer gpuCount) { this.gpuCount = gpuCount; }
    public String getGpuDeviceIds() { return gpuDeviceIds; }
    public void setGpuDeviceIds(String gpuDeviceIds) { this.gpuDeviceIds = gpuDeviceIds; }
    public Date getDeployedTime() { return deployedTime; }
    public void setDeployedTime(Date deployedTime) { this.deployedTime = deployedTime; }
    public Date getStoppedTime() { return stoppedTime; }
    public void setStoppedTime(Date stoppedTime) { this.stoppedTime = stoppedTime; }
    public Date getLastHealthCheckTime() { return lastHealthCheckTime; }
    public void setLastHealthCheckTime(Date lastHealthCheckTime) { this.lastHealthCheckTime = lastHealthCheckTime; }
}
