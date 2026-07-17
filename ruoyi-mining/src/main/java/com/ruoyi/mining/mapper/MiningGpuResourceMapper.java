package com.ruoyi.mining.mapper;

import java.util.List;
import com.ruoyi.mining.domain.MiningGpuResource;

/**
 * GPU 资源数据访问接口。
 */
public interface MiningGpuResourceMapper
{
    /** 根据主键查询 GPU 资源 */
    public MiningGpuResource selectMiningGpuResourceById(Long id);

    /** 根据平台侧 GPU 编号查询资源，用于唯一性校验 */
    public MiningGpuResource selectByGpuNo(String gpuNo);

    /** 根据 Docker 设备编号查询资源，用于自动检测后的幂等同步 */
    public MiningGpuResource selectByDockerDeviceId(String dockerDeviceId);

    /** 按条件查询 GPU 资源列表 */
    public List<MiningGpuResource> selectMiningGpuResourceList(MiningGpuResource resource);

    /** 新增 GPU 资源 */
    public int insertMiningGpuResource(MiningGpuResource resource);

    /** 更新 GPU 资源 */
    public int updateMiningGpuResource(MiningGpuResource resource);

    /** 批量删除 GPU 资源 */
    public int deleteMiningGpuResourceByIds(Long[] ids);
}
