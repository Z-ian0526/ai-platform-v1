package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.MiningModelVersion;
import com.ruoyi.mining.domain.MiningTask;

public interface IMiningModelVersionService
{
    public MiningModelVersion selectById(Long id);

    public List<MiningModelVersion> listByModelId(Long modelId);

    public MiningModelVersion createVersion(Long modelId, String versionNo, Long packageFileId, String createBy);

    public int updateVersion(MiningModelVersion version);

    public MiningTask createParseTask(Long versionId, String createBy);

    public MiningTask createImageValidateTask(Long versionId, String createBy);

    public MiningTask createDeployTask(Long versionId, String createBy);

    public MiningTask createUndeployTask(Long versionId, String createBy);

    public MiningTask createRedeployTask(Long versionId, String createBy);
}
