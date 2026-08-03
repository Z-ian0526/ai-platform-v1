package com.ruoyi.mining.mapper;

import java.util.List;
import com.ruoyi.mining.domain.MiningDataset;

public interface MiningDatasetMapper
{
    public MiningDataset selectMiningDatasetById(Long id);

    public List<MiningDataset> selectMiningDatasetList(MiningDataset miningDataset);

    public int insertMiningDataset(MiningDataset miningDataset);

    public int updateMiningDataset(MiningDataset miningDataset);
    public int purgeMiningDataset(Long id);
}
