package com.ruoyi.mining.mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;

/**
 * 智能体聚合查询 Mapper。用于跨表统计、趋势等聚合查询。
 */
public interface MiningAgentMapper
{
    /** 统计数据集数 */
    public Long countDatasets();

    /** 统计模型数 */
    public Long countModels();

    /** 统计训练算法数 */
    public Long countTrainingAlgorithms();

    /** 统计指定时间前的数据集累计数 */
    public Long countDatasetsBefore(@Param("endTime") LocalDateTime endTime);

    /** 统计指定时间前的模型累计数 */
    public Long countModelsBefore(@Param("endTime") LocalDateTime endTime);

    /** 统计指定时间前的训练算法累计数 */
    public Long countTrainingAlgorithmsBefore(@Param("endTime") LocalDateTime endTime);

    /** 按专业统计资源数量 */
    public List<Map<String, Object>> selectResourceSpecialtyStats();

    /** 查询各场景状态 */
    public List<Map<String, Object>> selectSceneStatuses();

    /** 查询 agent 消息列表 */
    public List<Map<String, Object>> selectAgentMessages();
}
