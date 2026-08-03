package com.ruoyi.mining.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.mining.domain.MiningTrainingJob;

public interface MiningTrainingJobMapper
{
    MiningTrainingJob selectMiningTrainingJobById(Long id);

    List<MiningTrainingJob> selectMiningTrainingJobList(MiningTrainingJob job);

    int insertMiningTrainingJob(MiningTrainingJob job);

    int updateMiningTrainingJob(MiningTrainingJob job);

    int deleteMiningTrainingJobById(Long id);

    List<MiningTrainingJob> selectStaleRunningTrainingJobs(@Param("timeoutMinutes") Integer timeoutMinutes);
}
