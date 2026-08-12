package com.ruoyi.mining.service;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.mining.domain.MiningTrainingAlgorithm;

public interface IMiningTrainingAlgorithmService
{
    MiningTrainingAlgorithm selectMiningTrainingAlgorithmById(Long id);

    List<MiningTrainingAlgorithm> selectMiningTrainingAlgorithmList(MiningTrainingAlgorithm algorithm);

    int insertMiningTrainingAlgorithm(MiningTrainingAlgorithm algorithm);

    int updateMiningTrainingAlgorithm(MiningTrainingAlgorithm algorithm);

    int deleteMiningTrainingAlgorithmById(Long id);

    MiningTrainingAlgorithm uploadAlgorithm(String algorithmName, String algorithmCode, Long datasetSceneId, String algorithmType,
            String datasetType, String framework, String versionNo, String entrypoint, String defaultParamsJson,
            String description, MultipartFile file, String createBy);

    int changeStatus(Long id, String status, String updateBy);
}
