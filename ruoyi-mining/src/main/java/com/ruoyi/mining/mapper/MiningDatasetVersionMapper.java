package com.ruoyi.mining.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.mining.domain.MiningDatasetVersion;

public interface MiningDatasetVersionMapper
{
    public MiningDatasetVersion selectMiningDatasetVersionById(Long id);
    public List<MiningDatasetVersion> selectMiningDatasetVersionByDatasetId(Long datasetId);
    public int insertMiningDatasetVersion(MiningDatasetVersion version);
    public int updateMiningDatasetVersion(MiningDatasetVersion version);

    /** 只更新状态（不触发其他字段的空值覆盖） */
    public int updateStatus(@Param("id") Long id, @Param("status") String status);
}
