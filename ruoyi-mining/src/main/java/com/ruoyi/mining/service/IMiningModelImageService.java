package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.MiningModelImage;

public interface IMiningModelImageService
{
    public MiningModelImage selectMiningModelImageById(Long id);

    public List<MiningModelImage> selectMiningModelImageList(MiningModelImage miningModelImage);

    public int insertMiningModelImage(MiningModelImage miningModelImage);

    public int updateMiningModelImage(MiningModelImage miningModelImage);

    public List<MiningModelImage> selectMiningModelImageByModelId(Long modelId);
}
