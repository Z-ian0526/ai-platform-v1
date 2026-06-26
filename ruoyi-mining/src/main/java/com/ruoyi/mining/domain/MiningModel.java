package com.ruoyi.mining.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class MiningModel extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;
    private String modelName;
    private String modelType;
    private String owner;
    private String status;
    private String visibility;
    private Long currentVersionId;
    private String description;

    // Transient fields from joined tables
    private String versionNo;
    private String imageFullName;
    private String imageStatus;
    private String deployStatus;
    private String deployFailReason;
    private String serviceUrl;
    private String apiUrl;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public String getModelType() { return modelType; }
    public void setModelType(String modelType) { this.modelType = modelType; }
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
    public String getImageFullName() { return imageFullName; }
    public void setImageFullName(String imageFullName) { this.imageFullName = imageFullName; }
    public String getImageStatus() { return imageStatus; }
    public void setImageStatus(String imageStatus) { this.imageStatus = imageStatus; }
    public String getDeployStatus() { return deployStatus; }
    public void setDeployStatus(String deployStatus) { this.deployStatus = deployStatus; }
    public String getDeployFailReason() { return deployFailReason; }
    public void setDeployFailReason(String deployFailReason) { this.deployFailReason = deployFailReason; }
    public String getServiceUrl() { return serviceUrl; }
    public void setServiceUrl(String serviceUrl) { this.serviceUrl = serviceUrl; }
    public String getApiUrl() { return apiUrl; }
    public void setApiUrl(String apiUrl) { this.apiUrl = apiUrl; }
}
