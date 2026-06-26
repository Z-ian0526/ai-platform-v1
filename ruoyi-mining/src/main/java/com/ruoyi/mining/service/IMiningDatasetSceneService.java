package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.MiningDatasetScene;

public interface IMiningDatasetSceneService
{
    public List<MiningDatasetScene> listScenes();
    public MiningDatasetScene createScene(MiningDatasetScene scene, String createBy);
    public int disableScene(Long id, String updateBy);
}
