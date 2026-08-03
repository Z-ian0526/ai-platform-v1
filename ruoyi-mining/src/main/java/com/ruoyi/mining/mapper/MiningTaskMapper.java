package com.ruoyi.mining.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.mining.domain.MiningTask;

public interface MiningTaskMapper
{
    public MiningTask selectMiningTaskById(Long id);

    public List<MiningTask> selectMiningTaskList(MiningTask miningTask);

    public int insertMiningTask(MiningTask miningTask);

    public int updateMiningTask(MiningTask miningTask);

    public int retryMiningTask(Long id);

    public List<MiningTask> selectDispatchableTasks(@Param("limit") Integer limit);

    public int markExhaustedRetryTasks();

    public int markTaskQueued(@Param("id") Long id, @Param("streamKey") String streamKey,
            @Param("streamId") String streamId);

    public int markTaskRunning(@Param("id") Long id, @Param("workerId") String workerId);

    public int markTaskTimeout(Long id);
}
