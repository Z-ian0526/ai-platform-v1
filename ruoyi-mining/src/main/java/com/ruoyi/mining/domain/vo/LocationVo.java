package com.ruoyi.mining.domain.vo;

import java.io.Serializable;

/**
 * 位置信息 VO。
 */
public class LocationVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private Double lng;
    private Double lat;

    public LocationVo() {}
    public LocationVo(Double lng, Double lat) { this.lng = lng; this.lat = lat; }

    public Double getLng() { return lng; }
    public void setLng(Double lng) { this.lng = lng; }
    public Double getLat() { return lat; }
    public void setLat(Double lat) { this.lat = lat; }
}
