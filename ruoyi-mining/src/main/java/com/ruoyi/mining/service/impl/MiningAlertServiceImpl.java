package com.ruoyi.mining.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.mining.domain.MiningAlert;
import com.ruoyi.mining.mapper.MiningAlertMapper;
import com.ruoyi.mining.service.IMiningAlertService;

@Service
public class MiningAlertServiceImpl implements IMiningAlertService
{
    @Autowired
    private MiningAlertMapper miningAlertMapper;

    @Override
    public MiningAlert selectMiningAlertById(Long id)
    {
        return miningAlertMapper.selectMiningAlertById(id);
    }

    @Override
    public List<MiningAlert> selectMiningAlertList(MiningAlert alert)
    {
        return miningAlertMapper.selectMiningAlertList(alert);
    }

    @Override
    public int insertMiningAlert(MiningAlert alert)
    {
        return miningAlertMapper.insertMiningAlert(alert);
    }

    @Override
    public int updateMiningAlert(MiningAlert alert)
    {
        return miningAlertMapper.updateMiningAlert(alert);
    }

    @Override
    public int deleteMiningAlertById(Long id)
    {
        return miningAlertMapper.deleteMiningAlertById(id);
    }
}
