package com.ruoyi.mining.domain.vo;

import java.io.Serializable;

/**
 * 预警项 VO。
 */
public class AlertVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String id;
    private String sceneCode;
    private String level;
    private String title;
    private String description;
    private String time;
    private LocationVo location;
    private String featureId;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSceneCode() { return sceneCode; }
    public void setSceneCode(String sceneCode) { this.sceneCode = sceneCode; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public LocationVo getLocation() { return location; }
    public void setLocation(LocationVo location) { this.location = location; }
    public String getFeatureId() { return featureId; }
    public void setFeatureId(String featureId) { this.featureId = featureId; }
}
