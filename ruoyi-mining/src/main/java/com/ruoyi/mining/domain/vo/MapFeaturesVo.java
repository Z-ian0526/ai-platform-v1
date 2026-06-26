package com.ruoyi.mining.domain.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 地图图元响应 VO。
 */
public class MapFeaturesVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private List<MapFeatureVo> features;
    private Long total;

    public List<MapFeatureVo> getFeatures() { return features; }
    public void setFeatures(List<MapFeatureVo> features) { this.features = features; }
    public Long getTotal() { return total; }
    public void setTotal(Long total) { this.total = total; }
}
