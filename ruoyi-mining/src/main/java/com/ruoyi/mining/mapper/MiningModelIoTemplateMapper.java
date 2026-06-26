package com.ruoyi.mining.mapper;

import com.ruoyi.mining.domain.MiningModelIoTemplate;

public interface MiningModelIoTemplateMapper
{
    public MiningModelIoTemplate selectTemplateByModelId(Long modelId);
    public int insertMiningModelIoTemplate(MiningModelIoTemplate template);
    public int updateMiningModelIoTemplate(MiningModelIoTemplate template);
}
