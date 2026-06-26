package com.ruoyi.mining.domain.vo;

import java.io.Serializable;
import java.util.Map;

/**
 * 单个地图图元 VO。
 */
public class MapFeatureVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String id;
    private String layerType;
    private Object geometry;
    private Map<String, Object> properties;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getLayerType() { return layerType; }
    public void setLayerType(String layerType) { this.layerType = layerType; }
    public Object getGeometry() { return geometry; }
    public void setGeometry(Object geometry) { this.geometry = geometry; }
    public Map<String, Object> getProperties() { return properties; }
    public void setProperties(Map<String, Object> properties) { this.properties = properties; }
}
