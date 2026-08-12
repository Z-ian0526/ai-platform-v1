package com.ruoyi.mining.domain;

import java.util.Date;
import com.ruoyi.common.core.domain.BaseEntity;

public class MiningTrainingJob extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;
    private String jobNo;
    private Long algorithmId;
    private String algorithmName;
    private Long datasetId;
    private String datasetName;
    private Long datasetVersionId;
    private String datasetVersionNo;
    private Long taskId;
    private String status;
    private String stage;
    private Integer progress;
    private String paramsJson;
    private Double cpuLimit;
    private String memoryLimit;
    private Integer gpuCount;
    private String gpuDeviceIds;
    private Integer timeoutMinutes;
    private String metricsJson;
    private Long artifactFileId;
    private Long modelFileId;
    private Long logFileId;
    private String outputSummary;
    private String localWorkDir;
    private String localResourceStatus;
    private Long localResourceSize;
    private Integer localResourceFileCount;
    private String failReason;
    private Date startedTime;
    private Date finishedTime;
    private Date cleanedTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getJobNo() { return jobNo; }
    public void setJobNo(String jobNo) { this.jobNo = jobNo; }
    public Long getAlgorithmId() { return algorithmId; }
    public void setAlgorithmId(Long algorithmId) { this.algorithmId = algorithmId; }
    public String getAlgorithmName() { return algorithmName; }
    public void setAlgorithmName(String algorithmName) { this.algorithmName = algorithmName; }
    public Long getDatasetId() { return datasetId; }
    public void setDatasetId(Long datasetId) { this.datasetId = datasetId; }
    public String getDatasetName() { return datasetName; }
    public void setDatasetName(String datasetName) { this.datasetName = datasetName; }
    public Long getDatasetVersionId() { return datasetVersionId; }
    public void setDatasetVersionId(Long datasetVersionId) { this.datasetVersionId = datasetVersionId; }
    public String getDatasetVersionNo() { return datasetVersionNo; }
    public void setDatasetVersionNo(String datasetVersionNo) { this.datasetVersionNo = datasetVersionNo; }
    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getStage() { return stage; }
    public void setStage(String stage) { this.stage = stage; }
    public Integer getProgress() { return progress; }
    public void setProgress(Integer progress) { this.progress = progress; }
    public String getParamsJson() { return paramsJson; }
    public void setParamsJson(String paramsJson) { this.paramsJson = paramsJson; }
    public Double getCpuLimit() { return cpuLimit; }
    public void setCpuLimit(Double cpuLimit) { this.cpuLimit = cpuLimit; }
    public String getMemoryLimit() { return memoryLimit; }
    public void setMemoryLimit(String memoryLimit) { this.memoryLimit = memoryLimit; }
    public Integer getGpuCount() { return gpuCount; }
    public void setGpuCount(Integer gpuCount) { this.gpuCount = gpuCount; }
    public String getGpuDeviceIds() { return gpuDeviceIds; }
    public void setGpuDeviceIds(String gpuDeviceIds) { this.gpuDeviceIds = gpuDeviceIds; }
    public Integer getTimeoutMinutes() { return timeoutMinutes; }
    public void setTimeoutMinutes(Integer timeoutMinutes) { this.timeoutMinutes = timeoutMinutes; }
    public String getMetricsJson() { return metricsJson; }
    public void setMetricsJson(String metricsJson) { this.metricsJson = metricsJson; }
    public Long getArtifactFileId() { return artifactFileId; }
    public void setArtifactFileId(Long artifactFileId) { this.artifactFileId = artifactFileId; }
    public Long getModelFileId() { return modelFileId; }
    public void setModelFileId(Long modelFileId) { this.modelFileId = modelFileId; }
    public Long getLogFileId() { return logFileId; }
    public void setLogFileId(Long logFileId) { this.logFileId = logFileId; }
    public String getOutputSummary() { return outputSummary; }
    public void setOutputSummary(String outputSummary) { this.outputSummary = outputSummary; }
    public String getLocalWorkDir() { return localWorkDir; }
    public void setLocalWorkDir(String localWorkDir) { this.localWorkDir = localWorkDir; }
    public String getLocalResourceStatus() { return localResourceStatus; }
    public void setLocalResourceStatus(String localResourceStatus) { this.localResourceStatus = localResourceStatus; }
    public Long getLocalResourceSize() { return localResourceSize; }
    public void setLocalResourceSize(Long localResourceSize) { this.localResourceSize = localResourceSize; }
    public Integer getLocalResourceFileCount() { return localResourceFileCount; }
    public void setLocalResourceFileCount(Integer localResourceFileCount) { this.localResourceFileCount = localResourceFileCount; }
    public String getFailReason() { return failReason; }
    public void setFailReason(String failReason) { this.failReason = failReason; }
    public Date getStartedTime() { return startedTime; }
    public void setStartedTime(Date startedTime) { this.startedTime = startedTime; }
    public Date getFinishedTime() { return finishedTime; }
    public void setFinishedTime(Date finishedTime) { this.finishedTime = finishedTime; }
    public Date getCleanedTime() { return cleanedTime; }
    public void setCleanedTime(Date cleanedTime) { this.cleanedTime = cleanedTime; }
}


