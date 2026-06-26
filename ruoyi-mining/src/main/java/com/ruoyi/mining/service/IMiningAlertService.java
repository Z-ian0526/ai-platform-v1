package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.MiningAlert;

public interface IMiningAlertService
{
    MiningAlert selectMiningAlertById(Long id);

    List<MiningAlert> selectMiningAlertList(MiningAlert alert);

    int insertMiningAlert(MiningAlert alert);

    int updateMiningAlert(MiningAlert alert);

    int deleteMiningAlertById(Long id);
}
