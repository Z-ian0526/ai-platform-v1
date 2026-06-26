package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.MiningTaskLog;

public interface IMiningTaskLogService
{
    public int log(Long taskId, String logLevel, String message);

    public List<MiningTaskLog> selectLogsByTaskId(Long taskId);
}
