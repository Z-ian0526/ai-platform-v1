package com.ruoyi.mining.domain;

import java.util.Date;
import com.ruoyi.common.core.domain.BaseEntity;

public class MiningDataset extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;
    private String datasetName;
    private String sceneCode;
    private String dataType;
    private Long datasetSceneId;
    private String datasetSceneName;
    private String taskScene;
    private String dataTypeSource;
    private String storageLocation;
    private String apiUrl;
    private String regionExtent;
    private Date timeStart;
    private Date timeEnd;
    private String owner;
    private String status;
    private Long currentVersionId;
    private Long currentTrainVersionId;
    private Long currentTestVersionId;
    private String callConfig;
    private String tags;
    private String description;
    private String fileExt;
    private String originalName;
    private String currentVersionNo;
    private String currentTrainVersionNo;
    private String currentTestVersionNo;
    private Integer currentVersionFileCount;
    private Long currentVersionTotalSize;
    private String subsetType;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public String getDatasetName()
    {
        return datasetName;
    }

    public void setDatasetName(String datasetName)
    {
        this.datasetName = datasetName;
    }

    public String getSceneCode()
    {
        return sceneCode;
    }

    public void setSceneCode(String sceneCode)
    {
        this.sceneCode = sceneCode;
    }

    public String getDataType()
    {
        return dataType;
    }

    public void setDataType(String dataType)
    {
        this.dataType = dataType;
    }

    public Long getDatasetSceneId() { return datasetSceneId; }
    public void setDatasetSceneId(Long datasetSceneId) { this.datasetSceneId = datasetSceneId; }
    public String getDatasetSceneName() { return datasetSceneName; }
    public void setDatasetSceneName(String datasetSceneName) { this.datasetSceneName = datasetSceneName; }
    public String getTaskScene() { return taskScene; }
    public void setTaskScene(String taskScene) { this.taskScene = taskScene; }
    public String getDataTypeSource() { return dataTypeSource; }
    public void setDataTypeSource(String dataTypeSource) { this.dataTypeSource = dataTypeSource; }

    public String getStorageLocation()
    {
        return storageLocation;
    }

    public void setStorageLocation(String storageLocation)
    {
        this.storageLocation = storageLocation;
    }

    public String getApiUrl()
    {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl)
    {
        this.apiUrl = apiUrl;
    }

    public String getRegionExtent()
    {
        return regionExtent;
    }

    public void setRegionExtent(String regionExtent)
    {
        this.regionExtent = regionExtent;
    }

    public Date getTimeStart()
    {
        return timeStart;
    }

    public void setTimeStart(Date timeStart)
    {
        this.timeStart = timeStart;
    }

    public Date getTimeEnd()
    {
        return timeEnd;
    }

    public void setTimeEnd(Date timeEnd)
    {
        this.timeEnd = timeEnd;
    }

    public String getOwner()
    {
        return owner;
    }

    public void setOwner(String owner)
    {
        this.owner = owner;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Long getCurrentVersionId()
    {
        return currentVersionId;
    }

    public void setCurrentVersionId(Long currentVersionId)
    {
        this.currentVersionId = currentVersionId;
    }

    public Long getCurrentTrainVersionId() { return currentTrainVersionId; }
    public void setCurrentTrainVersionId(Long currentTrainVersionId) { this.currentTrainVersionId = currentTrainVersionId; }
    public Long getCurrentTestVersionId() { return currentTestVersionId; }
    public void setCurrentTestVersionId(Long currentTestVersionId) { this.currentTestVersionId = currentTestVersionId; }

    public String getCallConfig()
    {
        return callConfig;
    }

    public void setCallConfig(String callConfig)
    {
        this.callConfig = callConfig;
    }

    public String getTags()
    {
        return tags;
    }

    public void setTags(String tags)
    {
        this.tags = tags;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public String getFileExt() { return fileExt; }
    public void setFileExt(String fileExt) { this.fileExt = fileExt; }
    public String getOriginalName() { return originalName; }
    public void setOriginalName(String originalName) { this.originalName = originalName; }
    public String getCurrentVersionNo() { return currentVersionNo; }
    public void setCurrentVersionNo(String currentVersionNo) { this.currentVersionNo = currentVersionNo; }
    public String getCurrentTrainVersionNo() { return currentTrainVersionNo; }
    public void setCurrentTrainVersionNo(String currentTrainVersionNo) { this.currentTrainVersionNo = currentTrainVersionNo; }
    public String getCurrentTestVersionNo() { return currentTestVersionNo; }
    public void setCurrentTestVersionNo(String currentTestVersionNo) { this.currentTestVersionNo = currentTestVersionNo; }
    public Integer getCurrentVersionFileCount() { return currentVersionFileCount; }
    public void setCurrentVersionFileCount(Integer currentVersionFileCount) { this.currentVersionFileCount = currentVersionFileCount; }
    public Long getCurrentVersionTotalSize() { return currentVersionTotalSize; }
    public void setCurrentVersionTotalSize(Long currentVersionTotalSize) { this.currentVersionTotalSize = currentVersionTotalSize; }
    public String getSubsetType() { return subsetType; }
    public void setSubsetType(String subsetType) { this.subsetType = subsetType; }

}
