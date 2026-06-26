package com.ruoyi.mining.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mining.domain.MiningTaskLog;
import com.ruoyi.mining.mapper.MiningTaskLogMapper;
import com.ruoyi.mining.service.IMiningTaskLogService;

@Service
public class MiningTaskLogServiceImpl implements IMiningTaskLogService
{
    @Autowired
    private MiningTaskLogMapper miningTaskLogMapper;

    @Override
    public int log(Long taskId, String logLevel, String message)
    {
        MiningTaskLog log = new MiningTaskLog();
        log.setTaskId(taskId);
        log.setLogLevel(logLevel);
        log.setMessage(message);
        return miningTaskLogMapper.insertMiningTaskLog(log);
    }

    @Override
    public List<MiningTaskLog> selectLogsByTaskId(Long taskId)
    {
        return miningTaskLogMapper.selectMiningTaskLogByTaskId(taskId);
    }
}
