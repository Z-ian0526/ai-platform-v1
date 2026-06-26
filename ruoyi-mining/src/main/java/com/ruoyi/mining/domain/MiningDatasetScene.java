package com.ruoyi.mining.domain;

import com.ruoyi.common.core.domain.BaseEntity;

public class MiningDatasetScene extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;
    private String sceneCode;
    private String sceneName;
    private Integer sort;
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSceneCode() { return sceneCode; }
    public void setSceneCode(String sceneCode) { this.sceneCode = sceneCode; }
    public String getSceneName() { return sceneName; }
    public void setSceneName(String sceneName) { this.sceneName = sceneName; }
    public Integer getSort() { return sort; }
    public void setSort(Integer sort) { this.sort = sort; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
