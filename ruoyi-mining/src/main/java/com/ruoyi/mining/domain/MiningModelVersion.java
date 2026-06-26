package com.ruoyi.mining.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class MiningModelVersion extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long modelId;
    private String versionNo;
    private Long packageFileId;
    private String manifestJson;
    private String updateDesc;
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getModelId() { return modelId; }
    public void setModelId(Long modelId) { this.modelId = modelId; }
    public String getVersionNo() { return versionNo; }
    public void setVersionNo(String versionNo) { this.versionNo = versionNo; }
    public Long getPackageFileId() { return packageFileId; }
    public void setPackageFileId(Long packageFileId) { this.packageFileId = packageFileId; }
    public String getManifestJson() { return manifestJson; }
    public void setManifestJson(String manifestJson) { this.manifestJson = manifestJson; }
    public String getUpdateDesc() { return updateDesc; }
    public void setUpdateDesc(String updateDesc) { this.updateDesc = updateDesc; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
