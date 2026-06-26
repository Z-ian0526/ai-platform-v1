package com.ruoyi.mining.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mining.domain.MiningModel;
import com.ruoyi.mining.domain.MiningModelApiConfig;
import com.ruoyi.mining.mapper.MiningModelApiConfigMapper;
import com.ruoyi.mining.service.IMiningModelApiConfigService;
import com.ruoyi.mining.service.IMiningModelService;

@Service
public class MiningModelApiConfigServiceImpl implements IMiningModelApiConfigService
{
    @Autowired
    private MiningModelApiConfigMapper mapper;

    @Autowired
    private IMiningModelService modelService;

    @Override
    public MiningModelApiConfig getConfig(Long modelId)
    {
        return mapper.selectConfigByModelId(modelId);
    }

    @Override
    public int saveOrUpdate(MiningModelApiConfig config)
    {
        // Ensure versionId is never null
        if (config.getVersionId() == null && config.getModelId() != null)
        {
            String username = config.getCreateBy() != null ? config.getCreateBy() : "system";
            config.setVersionId(modelService.ensureCurrentVersionId(config.getModelId(), username));
        }
        MiningModelApiConfig existing = mapper.selectConfigByModelId(config.getModelId());
        if (existing != null)
        {
            config.setId(existing.getId());
            config.setUpdateBy(config.getCreateBy());
            return mapper.updateMiningModelApiConfig(config);
        }
        return mapper.insertMiningModelApiConfig(config);
    }
}
