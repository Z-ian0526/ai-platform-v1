package com.ruoyi.mining.domain;

/**
 * 版本文件树节点 — 对应 mining_dataset_version_file_tree 表。
 * 自引用 parent_id 构建目录树，leaf 节点（entry_type='FILE'）
 * 通过 object_key 指向 OSS 中该文件的实际存储位置。
 */
public class MiningDatasetVersionFileTree
{
    private Long id;
    private Long versionId;
    private Long parentId;
    private String entryName;
    private String entryPath;
    private String entryType;    // "DIR" | "FILE"
    private String fileExt;
    private Long fileSize;
    private String mimeType;
    private String objectKey;
    private String checksum;
    private Integer sortOrder;
    private Boolean available;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getVersionId() { return versionId; }
    public void setVersionId(Long versionId) { this.versionId = versionId; }

    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }

    public String getEntryName() { return entryName; }
    public void setEntryName(String entryName) { this.entryName = entryName; }

    public String getEntryPath() { return entryPath; }
    public void setEntryPath(String entryPath) { this.entryPath = entryPath; }

    public String getEntryType() { return entryType; }
    public void setEntryType(String entryType) { this.entryType = entryType; }

    public String getFileExt() { return fileExt; }
    public void setFileExt(String fileExt) { this.fileExt = fileExt; }

    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public String getObjectKey() { return objectKey; }
    public void setObjectKey(String objectKey) { this.objectKey = objectKey; }

    public String getChecksum() { return checksum; }
    public void setChecksum(String checksum) { this.checksum = checksum; }

    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }
}
