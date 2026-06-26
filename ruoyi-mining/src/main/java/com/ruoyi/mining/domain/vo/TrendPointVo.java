package com.ruoyi.mining.domain.vo;

import java.io.Serializable;

/**
 * 趋势数据点。
 */
public class TrendPointVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String date;
    private Integer count;

    public TrendPointVo() {}
    public TrendPointVo(String date, Integer count) { this.date = date; this.count = count; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public Integer getCount() { return count; }
    public void setCount(Integer count) { this.count = count; }
}
