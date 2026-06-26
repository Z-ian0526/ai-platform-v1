package com.ruoyi.mining.domain.vo;

import java.io.Serializable;

/**
 * KPI 指标项。
 */
public class KpiVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String label;
    private String value;
    private String trend;
    private String sceneCode;

    public KpiVo() {}
    public KpiVo(String label, String value, String trend, String sceneCode)
    {
        this.label = label;
        this.value = value;
        this.trend = trend;
        this.sceneCode = sceneCode;
    }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public String getTrend() { return trend; }
    public void setTrend(String trend) { this.trend = trend; }
    public String getSceneCode() { return sceneCode; }
    public void setSceneCode(String sceneCode) { this.sceneCode = sceneCode; }
}
