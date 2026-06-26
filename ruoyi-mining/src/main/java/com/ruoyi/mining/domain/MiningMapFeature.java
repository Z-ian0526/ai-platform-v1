package com.ruoyi.mining.domain;

import java.util.Date;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 地图图元。
 */
public class MiningMapFeature extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;
    private String layerType;
    private String geometryJson;
    private String propertiesJson;
    private String sceneCode;
    private Date createdTime;
    private Date updatedTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLayerType() { return layerType; }
    public void setLayerType(String layerType) { this.layerType = layerType; }
    public String getGeometryJson() { return geometryJson; }
    public void setGeometryJson(String geometryJson) { this.geometryJson = geometryJson; }
    public String getPropertiesJson() { return propertiesJson; }
    public void setPropertiesJson(String propertiesJson) { this.propertiesJson = propertiesJson; }
    public String getSceneCode() { return sceneCode; }
    public void setSceneCode(String sceneCode) { this.sceneCode = sceneCode; }
    public Date getCreatedTime() { return createdTime; }
    public void setCreatedTime(Date createdTime) { this.createdTime = createdTime; }
    public Date getUpdatedTime() { return updatedTime; }
    public void setUpdatedTime(Date updatedTime) { this.updatedTime = updatedTime; }
}
