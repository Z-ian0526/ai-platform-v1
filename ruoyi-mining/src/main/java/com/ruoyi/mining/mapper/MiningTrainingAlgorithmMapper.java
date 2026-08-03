package com.ruoyi.mining.mapper;

import java.util.List;
import com.ruoyi.mining.domain.MiningTrainingAlgorithm;

public interface MiningTrainingAlgorithmMapper
{
    MiningTrainingAlgorithm selectMiningTrainingAlgorithmById(Long id);

    List<MiningTrainingAlgorithm> selectMiningTrainingAlgorithmList(MiningTrainingAlgorithm algorithm);

    int insertMiningTrainingAlgorithm(MiningTrainingAlgorithm algorithm);

    int updateMiningTrainingAlgorithm(MiningTrainingAlgorithm algorithm);

    int deleteMiningTrainingAlgorithmById(Long id);
}
