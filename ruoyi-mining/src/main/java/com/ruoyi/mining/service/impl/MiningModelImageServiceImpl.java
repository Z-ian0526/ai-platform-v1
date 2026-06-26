package com.ruoyi.mining.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mining.domain.MiningModelImage;
import com.ruoyi.mining.mapper.MiningModelImageMapper;
import com.ruoyi.mining.service.IMiningModelImageService;

@Service
public class MiningModelImageServiceImpl implements IMiningModelImageService
{
    @Autowired
    private MiningModelImageMapper miningModelImageMapper;

    @Override
    public MiningModelImage selectMiningModelImageById(Long id)
    {
        return miningModelImageMapper.selectMiningModelImageById(id);
    }

    @Override
    public List<MiningModelImage> selectMiningModelImageList(MiningModelImage miningModelImage)
    {
        return miningModelImageMapper.selectMiningModelImageList(miningModelImage);
    }

    @Override
    public int insertMiningModelImage(MiningModelImage miningModelImage)
    {
        return miningModelImageMapper.insertMiningModelImage(miningModelImage);
    }

    @Override
    public int updateMiningModelImage(MiningModelImage miningModelImage)
    {
        return miningModelImageMapper.updateMiningModelImage(miningModelImage);
    }

    @Override
    public List<MiningModelImage> selectMiningModelImageByModelId(Long modelId)
    {
        return miningModelImageMapper.selectMiningModelImageByModelId(modelId);
    }
}
