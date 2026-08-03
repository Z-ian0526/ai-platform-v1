package com.ruoyi.mining.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class MiningModel extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;
    private String modelName;
    private Long datasetSceneId;
    private String modelType;
    private String taskScene;
    private String owner;
    private String status;
    private String visibility;
    private Long currentVersionId;
    private String description;

    // Transient fields from joined tables
    private String versionNo;
    private String datasetSceneName;
    private String imageFullName;
    private String imageStatus;
    private String imageFailReason;
    private String buildFailReason;
    private String deployStatus;
    private String deployFailReason;
    private String containerName;
    private String serviceUrl;
    private String apiUrl;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public Long getDatasetSceneId() { return datasetSceneId; }
    public void setDatasetSceneId(Long datasetSceneId) { this.datasetSceneId = datasetSceneId; }
    public String getModelType() { return modelType; }
    public void setModelType(String modelType) { this.modelType = modelType; }
    public String getTaskScene() { return taskScene; }
    public void setTaskScene(String taskScene) { this.taskScene = taskScene; }
    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getVisibility() { return visibility; }
    public void setVisibility(String visibility) { this.visibility = visibility; }
    public Long getCurrentVersionId() { return currentVersionId; }
    public void setCurrentVersionId(Long currentVersionId) { this.currentVersionId = currentVersionId; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getVersionNo() { return versionNo; }
    public void setVersionNo(String versionNo) { this.versionNo = versionNo; }
    public String getDatasetSceneName() { return datasetSceneName; }
    public void setDatasetSceneName(String datasetSceneName) { this.datasetSceneName = datasetSceneName; }
    public String getImageFullName() { return imageFullName; }
    public void setImageFullName(String imageFullName) { this.imageFullName = imageFullName; }
    public String getImageStatus() { return imageStatus; }
    public void setImageStatus(String imageStatus) { this.imageStatus = imageStatus; }
    public String getImageFailReason() { return imageFailReason; }
    public void setImageFailReason(String imageFailReason) { this.imageFailReason = imageFailReason; }
    public String getBuildFailReason() { return buildFailReason; }
    public void setBuildFailReason(String buildFailReason) { this.buildFailReason = buildFailReason; }
    public String getDeployStatus() { return deployStatus; }
    public void setDeployStatus(String deployStatus) { this.deployStatus = deployStatus; }
    public String getDeployFailReason() { return deployFailReason; }
    public void setDeployFailReason(String deployFailReason) { this.deployFailReason = deployFailReason; }
    public String getContainerName() { return containerName; }
    public void setContainerName(String containerName) { this.containerName = containerName; }
    public String getServiceUrl() { return serviceUrl; }
    public void setServiceUrl(String serviceUrl) { this.serviceUrl = serviceUrl; }
    public String getApiUrl() { return apiUrl; }
    public void setApiUrl(String apiUrl) { this.apiUrl = apiUrl; }
}
