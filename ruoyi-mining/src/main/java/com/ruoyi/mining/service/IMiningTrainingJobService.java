package com.ruoyi.mining.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.mining.domain.MiningTaskLog;
import com.ruoyi.mining.domain.MiningTrainingJob;

public interface IMiningTrainingJobService
{
    MiningTrainingJob selectMiningTrainingJobById(Long id);

    List<MiningTrainingJob> selectMiningTrainingJobList(MiningTrainingJob job);

    MiningTrainingJob createTrainingJob(MiningTrainingJob job, String createBy);

    int updateMiningTrainingJob(MiningTrainingJob job);

    void runTrainingJob(Long taskId, Long jobId);

    MiningTrainingJob restartTrainingJob(Long id, String createBy);

    int cancelTrainingJob(Long id, String updateBy);

    Map<String, Object> selectJobResources(Long id);

    Map<String, Object> listContainerFiles(Long id, String path);

    Map<String, Object> uploadTrainingArtifact(Long id, boolean force, String updateBy);

    int cleanupTrainingJob(Long id, String updateBy);

    int deleteTrainingJob(Long id, String updateBy);

    void recoverStaleRunningJobs();

    List<MiningTaskLog> selectJobLogs(Long id);
}

