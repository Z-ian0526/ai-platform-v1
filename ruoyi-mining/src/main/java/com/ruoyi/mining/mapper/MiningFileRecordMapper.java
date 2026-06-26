package com.ruoyi.mining.mapper;

import java.util.List;
import com.ruoyi.mining.domain.MiningFileRecord;

public interface MiningFileRecordMapper
{
    public MiningFileRecord selectMiningFileRecordById(Long id);

    public List<MiningFileRecord> selectMiningFileRecordList(MiningFileRecord miningFileRecord);

    public int insertMiningFileRecord(MiningFileRecord miningFileRecord);

    public int updateMiningFileRecord(MiningFileRecord miningFileRecord);

    public int deleteMiningFileRecordById(Long id);
}
