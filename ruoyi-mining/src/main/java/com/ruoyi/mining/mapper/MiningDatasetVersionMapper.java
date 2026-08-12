package com.ruoyi.mining.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.mining.domain.MiningDatasetVersion;

public interface MiningDatasetVersionMapper
{
    public MiningDatasetVersion selectMiningDatasetVersionById(Long id);
    public List<MiningDatasetVersion> selectMiningDatasetVersionByDatasetId(Long datasetId);
    public List<MiningDatasetVersion> selectMiningDatasetVersionByDatasetIdAndSubset(
            @Param("datasetId") Long datasetId, @Param("subsetType") String subsetType);
    public List<MiningDatasetVersion> selectMiningDatasetVersionByDatasetIdIncludingDeleted(Long datasetId);
    public List<String> selectAllVersionNosByDatasetId(Long datasetId);
    public MiningDatasetVersion selectByDatasetIdAndVersionNo(@Param("datasetId") Long datasetId,
            @Param("versionNo") String versionNo);
    public int insertMiningDatasetVersion(MiningDatasetVersion version);
    public int updateMiningDatasetVersion(MiningDatasetVersion version);

    /** 只更新状态（不触发其他字段的空值覆盖） */
    public int updateStatus(@Param("id") Long id, @Param("status") String status);
    public int purgeVersion(@Param("id") Long id, @Param("versionNo") String versionNo,
            @Param("updatedBy") String updatedBy);
}
