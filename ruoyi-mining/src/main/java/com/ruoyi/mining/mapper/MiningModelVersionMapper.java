package com.ruoyi.mining.mapper;

import java.util.List;
import com.ruoyi.mining.domain.MiningModelVersion;

public interface MiningModelVersionMapper
{
    public MiningModelVersion selectMiningModelVersionById(Long id);

    public List<MiningModelVersion> selectMiningModelVersionList(MiningModelVersion version);

    public int insertMiningModelVersion(MiningModelVersion version);

    public int updateMiningModelVersion(MiningModelVersion version);
}
