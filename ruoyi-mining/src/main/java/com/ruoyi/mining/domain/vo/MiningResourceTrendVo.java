package com.ruoyi.mining.domain.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 首页资源数量趋势。
 *
 * @author ruoyi
 */
public class MiningResourceTrendVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private List<String> dates;

    private List<Long> datasetCounts;

    private List<Long> modelCounts;

    private List<Long> trainingAlgorithmCounts;

    public List<String> getDates()
    {
        return dates;
    }

    public void setDates(List<String> dates)
    {
        this.dates = dates;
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
