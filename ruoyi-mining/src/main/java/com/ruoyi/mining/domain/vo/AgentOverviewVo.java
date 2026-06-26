package com.ruoyi.mining.domain.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 智能体集群页面总览 VO。
 */
public class AgentOverviewVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private Long datasetCount;
    private Long modelCount;
    private List<SceneStatusVo> sceneStatuses;
    private List<KpiVo> kpis;
    private String lastUpdated;

    public Long getDatasetCount() { return datasetCount; }
    public void setDatasetCount(Long datasetCount) { this.datasetCount = datasetCount; }
    public Long getModelCount() { return modelCount; }
    public void setModelCount(Long modelCount) { this.modelCount = modelCount; }
    public List<SceneStatusVo> getSceneStatuses() { return sceneStatuses; }
    public void setSceneStatuses(List<SceneStatusVo> sceneStatuses) { this.sceneStatuses = sceneStatuses; }
    public List<KpiVo> getKpis() { return kpis; }
    public void setKpis(List<KpiVo> kpis) { this.kpis = kpis; }
    public String getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(String lastUpdated) { this.lastUpdated = lastUpdated; }
}
