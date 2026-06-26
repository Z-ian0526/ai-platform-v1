package com.ruoyi.mining.mapper;

import java.util.List;
import java.util.Map;

/**
 * 智能体聚合查询 Mapper。用于跨表统计、趋势等聚合查询。
 */
public interface MiningAgentMapper
{
    /** 统计数据集数 */
    public Long countDatasets();

    /** 统计模型数 */
    public Long countModels();

    /** 查询各场景状态 */
    public List<Map<String, Object>> selectSceneStatuses();

    /** 查询 agent 消息列表 */
    public List<Map<String, Object>> selectAgentMessages();
}
