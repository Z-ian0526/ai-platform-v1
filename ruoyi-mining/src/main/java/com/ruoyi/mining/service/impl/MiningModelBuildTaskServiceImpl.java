package com.ruoyi.mining.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mining.domain.MiningModelBuildTask;
import com.ruoyi.mining.mapper.MiningModelBuildTaskMapper;
import com.ruoyi.mining.service.IMiningModelBuildTaskService;

@Service
public class MiningModelBuildTaskServiceImpl implements IMiningModelBuildTaskService
{
    @Autowired
    private MiningModelBuildTaskMapper mapper;

    @Override
    public MiningModelBuildTask selectById(Long id)
    {
        return mapper.selectById(id);
    }

    @Override
    public List<MiningModelBuildTask> selectByModelId(Long modelId)
    {
        return mapper.selectByModelId(modelId);
    }

    @Override
    public int create(MiningModelBuildTask task)
    {
        return mapper.insert(task);
    }

    @Override
    public int update(MiningModelBuildTask task)
    {
        return mapper.update(task);
    }
}
