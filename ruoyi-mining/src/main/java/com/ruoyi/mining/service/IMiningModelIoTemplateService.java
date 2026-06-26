package com.ruoyi.mining.service;

import com.ruoyi.mining.domain.MiningModelIoTemplate;

public interface IMiningModelIoTemplateService
{
    public MiningModelIoTemplate getTemplate(Long modelId);
    public int saveOrUpdate(MiningModelIoTemplate template);
}
