package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.MiningGpuResource;

/**
 * GPU 资源业务接口。
 */
public interface IMiningGpuResourceService
{
    /** 根据主键查询 GPU 资源 */
    public MiningGpuResource selectMiningGpuResourceById(Long id);

    /** 按条件查询 GPU 资源列表 */
    public List<MiningGpuResource> selectMiningGpuResourceList(MiningGpuResource resource);

    /** 查询可用于模型部署的启用 GPU */
    public List<MiningGpuResource> selectEnabledGpuResources();

    /**
     * 检测本机 NVIDIA GPU 并同步到资源表。
     *
     * @param username 操作人，用于写入创建人或更新人
     * @return 同步后的完整 GPU 资源列表
     */
    public List<MiningGpuResource> detectAndSyncLocalGpuResources(String username);

    /** 新增 GPU 资源 */
    public int insertMiningGpuResource(MiningGpuResource resource);

    /** 更新 GPU 资源 */
    public int updateMiningGpuResource(MiningGpuResource resource);

    /** 批量删除 GPU 资源 */
    public int deleteMiningGpuResourceByIds(Long[] ids);
}
