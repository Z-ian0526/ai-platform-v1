package com.ruoyi.mining.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * GPU 资源配置。
 * <p>
 * 记录平台可调度的物理 GPU 与 Docker 设备编号映射，用于模型部署时选择算力资源。
 */
public class MiningGpuResource extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键 ID */
    private Long id;

    /** 平台侧展示编号，从 1 开始递增 */
    private String gpuNo;

    /** GPU 型号，如 NVIDIA GeForce RTX 4090 */
    private String gpuModel;

    /** 显存容量，统一展示为 G 单位 */
    private String gpuMemory;

    /** Docker/NVIDIA Runtime 使用的设备编号，通常从 0 开始 */
    private String dockerDeviceId;

    /** 状态：0 启用，1 停用 */
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getGpuNo() { return gpuNo; }
    public void setGpuNo(String gpuNo) { this.gpuNo = gpuNo; }
    public String getGpuModel() { return gpuModel; }
    public void setGpuModel(String gpuModel) { this.gpuModel = gpuModel; }
    public String getGpuMemory() { return gpuMemory; }
    public void setGpuMemory(String gpuMemory) { this.gpuMemory = gpuMemory; }
    public String getDockerDeviceId() { return dockerDeviceId; }
    public void setDockerDeviceId(String dockerDeviceId) { this.dockerDeviceId = dockerDeviceId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
