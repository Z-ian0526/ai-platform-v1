package com.ruoyi.mining.service;

import java.util.List;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.mining.domain.MiningModel;
import com.ruoyi.mining.domain.MiningModelImage;

public interface IMiningModelService
{
    public MiningModel selectMiningModelById(Long id);

    public List<MiningModel> selectMiningModelList(MiningModel miningModel);

    public int insertMiningModel(MiningModel miningModel);

    public int updateMiningModel(MiningModel miningModel);

    public MiningModel uploadModel(String modelName, String modelType, String versionNo,
            Integer containerPort, String healthCheckPath, String predictPath,
            String inputSchema, String outputSchema, String sourceType, String imageRef,
            MultipartFile file, String createBy);

    public int deleteMiningModel(Long id);

    public com.ruoyi.mining.domain.MiningTask createParseTask(Long id, String createBy);

    public com.ruoyi.mining.domain.MiningTask createImageValidateTask(Long id, String createBy);

    public com.ruoyi.mining.domain.MiningTask createImageBuildTask(Long id, String createBy);

    public com.ruoyi.mining.domain.MiningTask createDeployTask(Long id, String createBy);

    public com.ruoyi.mining.domain.MiningTask createUndeployTask(Long id, String createBy);

    public com.ruoyi.mining.domain.MiningTask createRedeployTask(Long id, String createBy);

    public Map<String, Object> deployNow(Long id, String createBy);

    public Map<String, Object> redeployNow(Long id, String createBy);

    public Map<String, Object> stopNow(Long id, String createBy);

    public Map<String, Object> startNow(Long id, String createBy);

    public Map<String, Object> detectIoTemplate(Long id, String updateBy);

    public void changeStatus(Long id, String newStatus, String updateBy);

    public Long ensureCurrentVersionId(Long modelId, String username);

    public MiningModelImage registerImage(Long modelId, String registry, String project,
            String imageName, String tag, String digest, Integer port, String healthCheckPath,
            String predictPath, String createBy);

    public List<MiningModelImage> listImages(Long modelId);
}
