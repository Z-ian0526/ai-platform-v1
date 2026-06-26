package com.ruoyi.mining.mapper;

import com.ruoyi.mining.domain.MiningHarborConfig;

public interface MiningHarborConfigMapper
{
    MiningHarborConfig selectLatestSuccess();

    MiningHarborConfig selectLatest();

    int insertMiningHarborConfig(MiningHarborConfig config);
}
