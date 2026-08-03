package com.ruoyi.mining.domain;

import java.util.Date;

public class MiningDatasetVersion
{
    private Long id;
    private Long datasetId;
    private String versionNo;
    private Long fileRecordId;
    private String checksum;
    private String status;
    private String createdBy;
    private Date createdTime;
    private String updatedBy;
    private Date updatedTime;
    private String remark;
    private String originalName;
    private Long fileSize;
    private String fileExt;
    private String subsetType;

    // v2 新增：多文件数据集支持
    private Long archiveFileId;   // 指向原始压缩包的 MiningFileRecord.id
    private Integer fileCount;    // 解压后文件总数
    private Long totalSize;       // 解压后总字节数

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getDatasetId() { return datasetId; }
    public void setDatasetId(Long datasetId) { this.datasetId = datasetId; }
    public String getVersionNo() { return versionNo; }
    public void setVersionNo(String versionNo) { this.versionNo = versionNo; }
    public Long getFileRecordId() { return fileRecordId; }
    public void setFileRecordId(Long fileRecordId) { this.fileRecordId = fileRecordId; }
    public String getChecksum() { return checksum; }
    public void setChecksum(String checksum) { this.checksum = checksum; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public Date getCreatedTime() { return createdTime; }
    public void setCreatedTime(Date createdTime) { this.createdTime = createdTime; }
    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
    public Date getUpdatedTime() { return updatedTime; }
    public void setUpdatedTime(Date updatedTime) { this.updatedTime = updatedTime; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getOriginalName() { return originalName; }
    public void setOriginalName(String originalName) { this.originalName = originalName; }
    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    public String getFileExt() { return fileExt; }
    public void setFileExt(String fileExt) { this.fileExt = fileExt; }
    public String getSubsetType() { return subsetType; }
    public void setSubsetType(String subsetType) { this.subsetType = subsetType; }

    public Long getArchiveFileId() { return archiveFileId; }
    public void setArchiveFileId(Long archiveFileId) { this.archiveFileId = archiveFileId; }
    public Integer getFileCount() { return fileCount; }
    public void setFileCount(Integer fileCount) { this.fileCount = fileCount; }
    public Long getTotalSize() { return totalSize; }
    public void setTotalSize(Long totalSize) { this.totalSize = totalSize; }
}
