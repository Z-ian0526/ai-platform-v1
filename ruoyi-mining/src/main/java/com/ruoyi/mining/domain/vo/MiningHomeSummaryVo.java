package com.ruoyi.mining.domain.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 首页总览数据。
 *
 * @author ruoyi
 */
public class MiningHomeSummaryVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private Long datasetCount;

    private Long modelCount;

    private Long trainingAlgorithmCount;

    private MiningResourceTrendVo resourceTrend;

    private MiningResourceSpecialtyStatsVo resourceSpecialtyStats;

    private List<MiningSceneCardVo> sceneCards;

    public Long getDatasetCount()
    {
        return datasetCount;
    }

    public void setDatasetCount(Long datasetCount)
    {
        this.datasetCount = datasetCount;
    }

    public Long getModelCount()
    {
        return modelCount;
    }

    public void setModelCount(Long modelCount)
    {
        this.modelCount = modelCount;
    }

    public Long getTrainingAlgorithmCount()
    {
        return trainingAlgorithmCount;
    }

    public void setTrainingAlgorithmCount(Long trainingAlgorithmCount)
    {
        this.trainingAlgorithmCount = trainingAlgorithmCount;
    }

    public MiningResourceTrendVo getResourceTrend()
    {
        return resourceTrend;
    }

    public void setResourceTrend(MiningResourceTrendVo resourceTrend)
    {
        this.resourceTrend = resourceTrend;
    }

    public MiningResourceSpecialtyStatsVo getResourceSpecialtyStats()
    {
        return resourceSpecialtyStats;
    }

    public void setResourceSpecialtyStats(MiningResourceSpecialtyStatsVo resourceSpecialtyStats)
    {
        this.resourceSpecialtyStats = resourceSpecialtyStats;
    }

    public List<MiningSceneCardVo> getSceneCards()
    {
        return sceneCards;
    }

    public void setSceneCards(List<MiningSceneCardVo> sceneCards)
    {
        this.sceneCards = sceneCards;
    }
}
