package com.ruoyi.mining.mapper;

import java.util.List;
import com.ruoyi.mining.domain.MiningModel;

public interface MiningModelMapper
{
    public MiningModel selectMiningModelById(Long id);

    public List<MiningModel> selectMiningModelList(MiningModel miningModel);

    public int insertMiningModel(MiningModel miningModel);

    public int updateMiningModel(MiningModel miningModel);

    public int deleteModelCallLogs(Long modelId);

    public int deleteModelDeploys(Long modelId);

    public int deleteModelApiConfigs(Long modelId);

    public int deleteModelIoTemplates(Long modelId);

    public int deleteModelBuildTasks(Long modelId);

    public int deleteModelImages(Long modelId);

    public int deleteModelVersions(Long modelId);

    public int deleteModelTestRecords(Long modelId);

    public int clearDatasetCallModelReferences(Long modelId);

    public int deleteMiningModelById(Long id);
}
