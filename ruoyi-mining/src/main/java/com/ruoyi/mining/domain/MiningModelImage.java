package com.ruoyi.mining.domain;

import java.util.Date;
import com.ruoyi.common.core.domain.BaseEntity;

public class MiningModelImage extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long modelId;
    private Long versionId;
    private String registry;
    private String project;
    private String imageName;
    private String tag;
    private String digest;
    private Integer port;
    private String healthCheckPath;
    private String predictPath;
    private String predictMethod;
    private String predictHeaders;
    private String startupCommand;
    private String scanStatus;
    private String scanRiskLevel;
    private String status;
    private Date validateTime;
    private String failReason;

    public Long getId()
    {
        return id;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getModelId()
    {
        return modelId;
    }

    public void setModelId(Long modelId)
    {
        this.modelId = modelId;
    }

    public Long getVersionId()
    {
        return versionId;
    }

    public void setVersionId(Long versionId)
    {
        this.versionId = versionId;
    }

    public String getRegistry()
    {
        return registry;
    }

    public void setRegistry(String registry)
    {
        this.registry = registry;
    }

    public String getProject()
    {
        return project;
    }

    public void setProject(String project)
    {
        this.project = project;
    }

    public String getImageName()
    {
        return imageName;
    }

    public void setImageName(String imageName)
    {
        this.imageName = imageName;
    }

    public String getTag()
    {
        return tag;
    }

    public void setTag(String tag)
    {
        this.tag = tag;
    }

    public String getDigest()
    {
        return digest;
    }

    public void setDigest(String digest)
    {
        this.digest = digest;
    }

    public Integer getPort()
    {
        return port;
    }

    public void setPort(Integer port)
    {
        this.port = port;
    }

    public String getHealthCheckPath()
    {
        return healthCheckPath;
    }

    public void setHealthCheckPath(String healthCheckPath)
    {
        this.healthCheckPath = healthCheckPath;
    }

    public String getPredictPath()
    {
        return predictPath;
    }

    public void setPredictPath(String predictPath)
    {
        this.predictPath = predictPath;
    }

    public String getPredictMethod()
    {
        return predictMethod;
    }

    public void setPredictMethod(String predictMethod)
    {
        this.predictMethod = predictMethod;
    }

    public String getPredictHeaders()
    {
        return predictHeaders;
    }

    public void setPredictHeaders(String predictHeaders)
    {
        this.predictHeaders = predictHeaders;
    }

    public String getStartupCommand()
    {
        return startupCommand;
    }

    public void setStartupCommand(String startupCommand)
    {
        this.startupCommand = startupCommand;
    }

    public String getScanStatus()
    {
        return scanStatus;
    }

    public void setScanStatus(String scanStatus)
    {
        this.scanStatus = scanStatus;
    }

    public String getScanRiskLevel()
    {
        return scanRiskLevel;
    }

    public void setScanRiskLevel(String scanRiskLevel)
    {
        this.scanRiskLevel = scanRiskLevel;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Date getValidateTime()
    {
        return validateTime;
    }

    public void setValidateTime(Date validateTime)
    {
        this.validateTime = validateTime;
    }

    public String getFailReason()
    {
        return failReason;
    }

    public void setFailReason(String failReason)
    {
        this.failReason = failReason;
    }

}
