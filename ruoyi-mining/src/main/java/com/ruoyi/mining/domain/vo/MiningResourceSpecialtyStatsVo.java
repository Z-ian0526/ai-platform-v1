package com.ruoyi.mining.domain.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 首页按专业聚合的资源统计。
 */
public class MiningResourceSpecialtyStatsVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private List<Long> specialtyIds;
    private List<String> specialtyNames;
    private List<Long> datasetCounts;
    private List<Long> modelCounts;
    private List<Long> trainingAlgorithmCounts;

    public List<Long> getSpecialtyIds()
    {
        return specialtyIds;
    }

    public void setSpecialtyIds(List<Long> specialtyIds)
    {
        this.specialtyIds = specialtyIds;
    }

    public List<String> getSpecialtyNames()
    {
        return specialtyNames;
    }

    public void setSpecialtyNames(List<String> specialtyNames)
    {
        this.specialtyNames = specialtyNames;
    }

    public List<Long> getDatasetCounts()
    {
        return datasetCounts;
    }

    public void setDatasetCounts(List<Long> datasetCounts)
    {
        this.datasetCounts = datasetCounts;
    }

    public List<Long> getModelCounts()
    {
        return modelCounts;
    }

    public void setModelCounts(List<Long> modelCounts)
    {
        this.modelCounts = modelCounts;
    }

    public List<Long> getTrainingAlgorithmCounts()
    {
        return trainingAlgorithmCounts;
    }

    public void setTrainingAlgorithmCounts(List<Long> trainingAlgorithmCounts)
    {
        this.trainingAlgorithmCounts = trainingAlgorithmCounts;
    }
}
