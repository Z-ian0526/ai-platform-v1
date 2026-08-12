package com.ruoyi.mining.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class MiningTrainingAlgorithm extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;
    private String algorithmName;
    private String algorithmCode;
    private Long datasetSceneId;
    private String datasetSceneName;
    private String algorithmType;
    private String datasetType;
    private String framework;
    private String versionNo;
    private Long packageFileId;
    private String trainingImageRef;
    private String imageStatus;
    private String imageFailReason;
    private Long imageBuildLogFileId;
    private String entrypoint;
    private String defaultParamsJson;
    private String status;
    private String description;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAlgorithmName() { return algorithmName; }
    public void setAlgorithmName(String algorithmName) { this.algorithmName = algorithmName; }
    public String getAlgorithmCode() { return algorithmCode; }
    public void setAlgorithmCode(String algorithmCode) { this.algorithmCode = algorithmCode; }
    public Long getDatasetSceneId() { return datasetSceneId; }
    public void setDatasetSceneId(Long datasetSceneId) { this.datasetSceneId = datasetSceneId; }
    public String getDatasetSceneName() { return datasetSceneName; }
    public void setDatasetSceneName(String datasetSceneName) { this.datasetSceneName = datasetSceneName; }
    public String getAlgorithmType() { return algorithmType; }
    public void setAlgorithmType(String algorithmType) { this.algorithmType = algorithmType; }
    public String getDatasetType() { return datasetType; }
    public void setDatasetType(String datasetType) { this.datasetType = datasetType; }
    public String getFramework() { return framework; }
    public void setFramework(String framework) { this.framework = framework; }
    public String getVersionNo() { return versionNo; }
    public void setVersionNo(String versionNo) { this.versionNo = versionNo; }
    public Long getPackageFileId() { return packageFileId; }
    public void setPackageFileId(Long packageFileId) { this.packageFileId = packageFileId; }
    public String getTrainingImageRef() { return trainingImageRef; }
    public void setTrainingImageRef(String trainingImageRef) { this.trainingImageRef = trainingImageRef; }
    public String getImageStatus() { return imageStatus; }
    public void setImageStatus(String imageStatus) { this.imageStatus = imageStatus; }
    public String getImageFailReason() { return imageFailReason; }
    public void setImageFailReason(String imageFailReason) { this.imageFailReason = imageFailReason; }
    public Long getImageBuildLogFileId() { return imageBuildLogFileId; }
    public void setImageBuildLogFileId(Long imageBuildLogFileId) { this.imageBuildLogFileId = imageBuildLogFileId; }
    public String getEntrypoint() { return entrypoint; }
    public void setEntrypoint(String entrypoint) { this.entrypoint = entrypoint; }
    public String getDefaultParamsJson() { return defaultParamsJson; }
    public void setDefaultParamsJson(String defaultParamsJson) { this.defaultParamsJson = defaultParamsJson; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}



