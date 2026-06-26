package com.ruoyi.mining.domain.vo;

import java.io.Serializable;

/**
 * 场景状态项。
 */
public class SceneStatusVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String sceneCode;
    private String status;

    public SceneStatusVo() {}
    public SceneStatusVo(String sceneCode, String status) { this.sceneCode = sceneCode; this.status = status; }

    public String getSceneCode() { return sceneCode; }
    public void setSceneCode(String sceneCode) { this.sceneCode = sceneCode; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
