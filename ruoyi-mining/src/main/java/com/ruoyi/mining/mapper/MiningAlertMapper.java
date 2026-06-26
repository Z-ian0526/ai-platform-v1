package com.ruoyi.mining.mapper;

import java.util.List;
import com.ruoyi.mining.domain.MiningAlert;

public interface MiningAlertMapper
{
    public MiningAlert selectMiningAlertById(Long id);

    public List<MiningAlert> selectMiningAlertList(MiningAlert alert);

    public int insertMiningAlert(MiningAlert alert);

    public int updateMiningAlert(MiningAlert alert);

    public int deleteMiningAlertById(Long id);
}
