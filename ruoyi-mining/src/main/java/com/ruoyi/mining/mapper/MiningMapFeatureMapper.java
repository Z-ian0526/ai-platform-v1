package com.ruoyi.mining.mapper;

import java.util.List;
import com.ruoyi.mining.domain.MiningMapFeature;

public interface MiningMapFeatureMapper
{
    public MiningMapFeature selectMiningMapFeatureById(Long id);

    public List<MiningMapFeature> selectMiningMapFeatureList(MiningMapFeature feature);

    public int insertMiningMapFeature(MiningMapFeature feature);

    public int updateMiningMapFeature(MiningMapFeature feature);

    public int deleteMiningMapFeatureById(Long id);
}
