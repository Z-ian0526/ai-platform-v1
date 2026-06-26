package com.ruoyi.mining.mapper;

import java.util.List;
import com.ruoyi.mining.domain.MiningDatasetScene;

public interface MiningDatasetSceneMapper
{
    public List<MiningDatasetScene> selectMiningDatasetSceneList(MiningDatasetScene scene);
    public MiningDatasetScene selectMiningDatasetSceneById(Long id);
    public int countDatasetsBySceneId(Long id);
    public int insertMiningDatasetScene(MiningDatasetScene scene);
    public int updateMiningDatasetScene(MiningDatasetScene scene);
}
