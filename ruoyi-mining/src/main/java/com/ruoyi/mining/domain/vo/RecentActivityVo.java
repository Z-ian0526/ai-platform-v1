package com.ruoyi.mining.domain.vo;

import java.io.Serializable;

/**
 * 近期活动项。
 */
public class RecentActivityVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String time;
    private String sceneCode;
    private String text;

    public RecentActivityVo() {}
    public RecentActivityVo(String time, String sceneCode, String text)
    {
        this.time = time;
        this.sceneCode = sceneCode;
        this.text = text;
    }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public String getSceneCode() { return sceneCode; }
    public void setSceneCode(String sceneCode) { this.sceneCode = sceneCode; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}
