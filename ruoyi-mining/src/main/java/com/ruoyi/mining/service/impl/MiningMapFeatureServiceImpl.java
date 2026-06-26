package com.ruoyi.mining.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.mining.domain.MiningMapFeature;
import com.ruoyi.mining.mapper.MiningMapFeatureMapper;
import com.ruoyi.mining.service.IMiningMapFeatureService;

@Service
public class MiningMapFeatureServiceImpl implements IMiningMapFeatureService
{
    @Autowired
    private MiningMapFeatureMapper miningMapFeatureMapper;

    @Override
    public MiningMapFeature selectMiningMapFeatureById(Long id)
    {
        return miningMapFeatureMapper.selectMiningMapFeatureById(id);
    }

    @Override
    public List<MiningMapFeature> selectMiningMapFeatureList(MiningMapFeature feature)
    {
        return miningMapFeatureMapper.selectMiningMapFeatureList(feature);
    }

    @Override
    public int insertMiningMapFeature(MiningMapFeature feature)
    {
        return miningMapFeatureMapper.insertMiningMapFeature(feature);
    }

    @Override
    public int updateMiningMapFeature(MiningMapFeature feature)
    {
        return miningMapFeatureMapper.updateMiningMapFeature(feature);
    }

    @Override
    public int deleteMiningMapFeatureById(Long id)
    {
        return miningMapFeatureMapper.deleteMiningMapFeatureById(id);
    }
}
