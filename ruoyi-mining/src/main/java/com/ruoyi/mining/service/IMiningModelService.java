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

    public MiningModel uploadModel(String modelName, String description, Long datasetSceneId, String modelType, String taskScene, String versionNo,
            Integer containerPort, Double cpuLimit, String memoryLimit, Integer gpuCount, String gpuDeviceIds,
            String healthCheckPath, String predictPath, String predictMethod, String predictHeaders, String inputSchema, String outputSchema,
            String sourceType, String imageRef, MultipartFile file, Long algorithmId, Long trainingJobId, String createBy);

    public int deleteMiningModel(Long id);

    public com.ruoyi.mining.domain.MiningTask createDeployTask(Long id, String createBy);

    public com.ruoyi.mining.domain.MiningTask createUndeployTask(Long id, String createBy);

    public com.ruoyi.mining.domain.MiningTask createRedeployTask(Long id, String createBy);

    public Map<String, Object> deployNow(Long id, String createBy);

    public Map<String, Object> deployNow(Long id, String createBy, DeploymentProgressListener listener);

    public Map<String, Object> redeployNow(Long id, String createBy);

    public Map<String, Object> stopNow(Long id, String createBy);

    public Map<String, Object> startNow(Long id, String createBy);

    public MiningModel syncRuntimeStatus(Long id, boolean autoStart, String updateBy);

    public Map<String, Object> detectIoTemplate(Long id, String updateBy);

    public void changeStatus(Long id, String newStatus, String updateBy);

    public Long ensureCurrentVersionId(Long modelId, String username);

    public List<MiningModelImage> listImages(Long modelId);

    public Map<String, Object> listContainerFiles(Long modelId, String path);

    @FunctionalInterface
    interface DeploymentProgressListener
    {
        void onProgress(String step, String message);
    }
}

