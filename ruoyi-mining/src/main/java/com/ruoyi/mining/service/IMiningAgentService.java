package com.ruoyi.mining.service;

import com.ruoyi.mining.domain.vo.AgentOverviewVo;

/**
 * 智能体集群聚合服务（简化版）。
 */
public interface IMiningAgentService
{
    /** 查询智能体总览 */
    AgentOverviewVo selectAgentOverview();
}
