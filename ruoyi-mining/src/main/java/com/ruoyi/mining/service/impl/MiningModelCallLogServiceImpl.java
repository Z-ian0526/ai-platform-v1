package com.ruoyi.mining.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mining.domain.MiningModelCallLog;
import com.ruoyi.mining.mapper.MiningModelCallLogMapper;
import com.ruoyi.mining.service.IMiningModelCallLogService;

@Service
public class MiningModelCallLogServiceImpl implements IMiningModelCallLogService
{
    @Autowired
    private MiningModelCallLogMapper mapper;

    @Override
    public MiningModelCallLog selectById(Long id)
    {
        return mapper.selectById(id);
    }

    @Override
    public List<MiningModelCallLog> selectByModelId(Long modelId)
    {
        return mapper.selectByModelId(modelId);
    }

    @Override
    public List<MiningModelCallLog> selectLogList(MiningModelCallLog log)
    {
        return mapper.selectLogList(log);
    }

    @Override
    public int create(MiningModelCallLog log)
    {
        return mapper.insert(log);
    }
}
