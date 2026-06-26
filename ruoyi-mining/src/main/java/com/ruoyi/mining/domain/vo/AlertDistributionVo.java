package com.ruoyi.mining.domain.vo;

import java.io.Serializable;

/**
 * 预警分布项。
 */
public class AlertDistributionVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String level;
    private Integer count;
    private Integer percent;

    public AlertDistributionVo() {}
    public AlertDistributionVo(String level, Integer count, Integer percent) { this.level = level; this.count = count; this.percent = percent; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public Integer getCount() { return count; }
    public void setCount(Integer count) { this.count = count; }
    public Integer getPercent() { return percent; }
    public void setPercent(Integer percent) { this.percent = percent; }
}
