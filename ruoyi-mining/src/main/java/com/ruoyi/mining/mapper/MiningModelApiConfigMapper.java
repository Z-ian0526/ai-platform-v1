package com.ruoyi.mining.mapper;

import com.ruoyi.mining.domain.MiningModelApiConfig;

public interface MiningModelApiConfigMapper
{
    public MiningModelApiConfig selectConfigByModelId(Long modelId);
    public int insertMiningModelApiConfig(MiningModelApiConfig config);
    public int updateMiningModelApiConfig(MiningModelApiConfig config);
}
