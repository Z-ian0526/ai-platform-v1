package com.ruoyi.mining.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningModel;
import com.ruoyi.mining.domain.MiningModelVersion;
import com.ruoyi.mining.domain.MiningTask;
import com.ruoyi.mining.mapper.MiningModelMapper;
import com.ruoyi.mining.mapper.MiningModelVersionMapper;
import com.ruoyi.mining.service.IMiningModelVersionService;
import com.ruoyi.mining.service.IMiningTaskService;

@Service
public class MiningModelVersionServiceImpl implements IMiningModelVersionService
{
    @Autowired
    private MiningModelVersionMapper versionMapper;

    @Autowired
    private MiningModelMapper modelMapper;

    @Autowired
    private IMiningTaskService miningTaskService;

    @Override
    public MiningModelVersion selectById(Long id)
    {
        return versionMapper.selectMiningModelVersionById(id);
    }

    @Override
    public List<MiningModelVersion> listByModelId(Long modelId)
    {
        MiningModelVersion query = new MiningModelVersion();
        query.setModelId(modelId);
        return versionMapper.selectMiningModelVersionList(query);
    }

    @Override
    @Transactional
    public MiningModelVersion createVersion(Long modelId, String versionNo, Long packageFileId, String createBy)
    {
        MiningModel model = modelMapper.selectMiningModelById(modelId);
        if (model == null)
        {
            throw new ServiceException("Model does not exist");
        }
        if (versionNo == null || versionNo.trim().isEmpty())
        {
            throw new ServiceException("Version number is required");
        }
        MiningModelVersion version = new MiningModelVersion();
        version.setModelId(modelId);
        version.setVersionNo(versionNo);
        version.setPackageFileId(packageFileId);
        version.setStatus(MiningConstants.MODEL_STATUS_PENDING_PARSE);
        version.setCreateBy(createBy);
        versionMapper.insertMiningModelVersion(version);

        MiningModel update = new MiningModel();
        update.setId(modelId);
        update.setCurrentVersionId(version.getId());
        update.setStatus(MiningConstants.MODEL_STATUS_PENDING_PARSE);
        update.setUpdateBy(createBy);
        modelMapper.updateMiningModel(update);
        return version;
    }

    @Override
    public int updateVersion(MiningModelVersion version)
    {
        return versionMapper.updateMiningModelVersion(version);
    }

    @Override
    public MiningTask createParseTask(Long versionId, String createBy)
    {
        return createVersionTask(versionId, createBy, MiningConstants.TASK_MODEL_PACKAGE_PARSE,
                MiningConstants.MODEL_STATUS_PENDING_PARSE);
    }

    @Override
    public MiningTask createImageValidateTask(Long versionId, String createBy)
    {
        return createVersionTask(versionId, createBy, MiningConstants.TASK_IMAGE_VALIDATE,
                MiningConstants.MODEL_STATUS_PENDING_IMAGE_VALIDATE);
    }

    @Override
    public MiningTask createDeployTask(Long versionId, String createBy)
    {
        return createVersionTask(versionId, createBy, MiningConstants.TASK_MODEL_DEPLOY,
                MiningConstants.MODEL_STATUS_PENDING_DEPLOY);
    }

    @Override
    public MiningTask createUndeployTask(Long versionId, String createBy)
    {
        return createVersionTask(versionId, createBy, MiningConstants.TASK_MODEL_UNDEPLOY, null);
    }

    @Override
    public MiningTask createRedeployTask(Long versionId, String createBy)
    {
        return createVersionTask(versionId, createBy, MiningConstants.TASK_MODEL_REDEPLOY,
                MiningConstants.MODEL_STATUS_PENDING_DEPLOY);
    }

    private MiningTask createVersionTask(Long versionId, String createBy, String taskType, String modelStatus)
    {
        MiningModelVersion version = versionMapper.selectMiningModelVersionById(versionId);
        if (version == null)
        {
            throw new ServiceException("Model version does not exist");
        }
        if (modelStatus != null)
        {
            MiningModel update = new MiningModel();
            update.setId(version.getModelId());
            update.setStatus(modelStatus);
            update.setCurrentVersionId(versionId);
            update.setUpdateBy(createBy);
            modelMapper.updateMiningModel(update);
        }
        return miningTaskService.createTask(taskType, "MODEL_VERSION", versionId, createBy);
    }
}
