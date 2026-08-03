package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.MiningTask;

public interface IMiningTaskService
{
    public MiningTask selectMiningTaskById(Long id);

    public List<MiningTask> selectMiningTaskList(MiningTask miningTask);

    public int insertMiningTask(MiningTask miningTask);

    public int updateMiningTask(MiningTask miningTask);

    public MiningTask createTask(String taskType, String bizType, Long bizId, String createBy);

    public int retryTask(Long id);

    public void enqueueTask(Long id);

    public void processSuccess(Long id, String result);

    public void processFailure(Long id, String reason);

    public boolean markRunning(Long id, String workerId);

    public void processTimeout(Long id, String reason);
}
