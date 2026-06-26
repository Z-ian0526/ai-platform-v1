package com.ruoyi.mining.domain.vo;

import java.io.Serializable;
import java.util.List;

/**
 * 趋势数据 VO。
 */
public class TrendDataVo implements Serializable
{
    private static final long serialVersionUID = 1L;

    private List<TrendPointVo> prospectingTrend;
    private List<AlertDistributionVo> alertDistribution;
    private List<RecentActivityVo> recentActivities;

    public List<TrendPointVo> getProspectingTrend() { return prospectingTrend; }
    public void setProspectingTrend(List<TrendPointVo> prospectingTrend) { this.prospectingTrend = prospectingTrend; }
    public List<AlertDistributionVo> getAlertDistribution() { return alertDistribution; }
    public void setAlertDistribution(List<AlertDistributionVo> alertDistribution) { this.alertDistribution = alertDistribution; }
    public List<RecentActivityVo> getRecentActivities() { return recentActivities; }
    public void setRecentActivities(List<RecentActivityVo> recentActivities) { this.recentActivities = recentActivities; }
}
