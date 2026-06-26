package com.ruoyi.mining.service;

import com.ruoyi.mining.domain.MiningModelApiConfig;

public interface IMiningModelApiConfigService
{
    public MiningModelApiConfig getConfig(Long modelId);
    public int saveOrUpdate(MiningModelApiConfig config);
}
