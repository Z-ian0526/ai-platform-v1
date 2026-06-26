package com.ruoyi.mining.service.impl;

import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.vo.MiningHomeSummaryVo;
import com.ruoyi.mining.domain.vo.MiningSceneCardVo;
import com.ruoyi.mining.mapper.MiningAgentMapper;
import com.ruoyi.mining.service.IMiningFoundationService;

/**
 * 矿产监管基础信息服务。
 *
 * @author ruoyi
 */
@Service
public class MiningFoundationServiceImpl implements IMiningFoundationService
{
    @Autowired
    private MiningAgentMapper miningAgentMapper;

    @Override
    public MiningHomeSummaryVo selectHomeSummary()
    {
        MiningHomeSummaryVo summary = new MiningHomeSummaryVo();

        // 从数据库实时查询数据集和模型数量
        Long datasetCount = 0L;
        Long modelCount = 0L;
        try { datasetCount = miningAgentMapper.countDatasets(); } catch (Exception ignored) {}
        try { modelCount = miningAgentMapper.countModels(); } catch (Exception ignored) {}
        summary.setDatasetCount(datasetCount);
        summary.setModelCount(modelCount);

        summary.setSceneCards(selectSceneCards());
        return summary;
    }

    @Override
    public List<MiningSceneCardVo> selectSceneCards()
    {
        return Arrays.asList(
                new MiningSceneCardVo(MiningConstants.SCENE_AI_PROSPECTING, "AI 找矿", "找矿线索、成矿概率和图斑识别结果入口。", "/mining/scenario/dashboard?sceneCode=" + MiningConstants.SCENE_AI_PROSPECTING, 1),
                new MiningSceneCardVo(MiningConstants.SCENE_MINING_MONITOR, "采矿监测", "矿区变化、开采活动和遥感监测结果入口。", "/mining/scenario/dashboard?sceneCode=" + MiningConstants.SCENE_MINING_MONITOR, 2),
                new MiningSceneCardVo(MiningConstants.SCENE_SHALE_GAS_WARNING, "页岩气预警", "页岩气风险、地震事件和预警等级入口。", "/mining/scenario/dashboard?sceneCode=" + MiningConstants.SCENE_SHALE_GAS_WARNING, 3));
    }
}
