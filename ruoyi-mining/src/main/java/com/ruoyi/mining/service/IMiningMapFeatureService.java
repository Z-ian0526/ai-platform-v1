package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.MiningMapFeature;

public interface IMiningMapFeatureService
{
    MiningMapFeature selectMiningMapFeatureById(Long id);

    List<MiningMapFeature> selectMiningMapFeatureList(MiningMapFeature feature);

    int insertMiningMapFeature(MiningMapFeature feature);

    int updateMiningMapFeature(MiningMapFeature feature);

    int deleteMiningMapFeatureById(Long id);
}
