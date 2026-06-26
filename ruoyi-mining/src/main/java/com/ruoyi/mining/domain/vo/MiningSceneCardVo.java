package com.ruoyi.mining.domain.vo;

import java.io.Serializable;

/**
 * 场景入口卡片。
 *
 * @author ruoyi
 */
public class MiningSceneCardVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String sceneCode;

    private String sceneName;

    private String description;

    private String dashboardRoute;

    private Integer sort;

    public MiningSceneCardVo()
    {
    }

    public MiningSceneCardVo(String sceneCode, String sceneName, String description, String dashboardRoute, Integer sort)
    {
        this.sceneCode = sceneCode;
        this.sceneName = sceneName;
        this.description = description;
        this.dashboardRoute = dashboardRoute;
        this.sort = sort;
    }

    public String getSceneCode()
    {
        return sceneCode;
    }

    public void setSceneCode(String sceneCode)
    {
        this.sceneCode = sceneCode;
    }

    public String getSceneName()
    {
        return sceneName;
    }

    public void setSceneName(String sceneName)
    {
        this.sceneName = sceneName;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public String getDashboardRoute()
    {
        return dashboardRoute;
    }

    public void setDashboardRoute(String dashboardRoute)
    {
        this.dashboardRoute = dashboardRoute;
    }

    public Integer getSort()
    {
        return sort;
    }

    public void setSort(Integer sort)
    {
        this.sort = sort;
    }
}
