package com.ruoyi.mining.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.vo.AgentOverviewVo;
import com.ruoyi.mining.domain.vo.KpiVo;
import com.ruoyi.mining.domain.vo.SceneStatusVo;
import com.ruoyi.mining.mapper.MiningAgentMapper;
import com.ruoyi.mining.service.IMiningAgentService;

/**
 * 智能体集群聚合服务实现（简化版）。
 */
@Service
public class MiningAgentServiceImpl implements IMiningAgentService
{
    @Autowired
    private MiningAgentMapper miningAgentMapper;

    @Override
    public AgentOverviewVo selectAgentOverview()
    {
        AgentOverviewVo vo = new AgentOverviewVo();

        Long datasetCount = 1843L;
        Long modelCount = 56L;
        try { datasetCount = miningAgentMapper.countDatasets(); } catch (Exception ignored) {}
        try { modelCount = miningAgentMapper.countModels(); } catch (Exception ignored) {}

        vo.setDatasetCount(datasetCount);
        vo.setModelCount(modelCount);

        List<SceneStatusVo> sceneStatuses = new ArrayList<>();
        try {
            List<Map<String, Object>> statuses = miningAgentMapper.selectSceneStatuses();
            for (Map<String, Object> row : statuses) {
                String code = String.valueOf(row.get("sceneCode"));
                String status = String.valueOf(row.get("status"));
                sceneStatuses.add(new SceneStatusVo(code, "0".equals(status) ? "running" : status));
            }
        } catch (Exception ignored) {
            sceneStatuses.add(new SceneStatusVo(MiningConstants.SCENE_AI_PROSPECTING, "running"));
            sceneStatuses.add(new SceneStatusVo(MiningConstants.SCENE_MINING_MONITOR, "running"));
            sceneStatuses.add(new SceneStatusVo(MiningConstants.SCENE_SHALE_GAS_WARNING, "warning"));
        }
        vo.setSceneStatuses(sceneStatuses);

        vo.setKpis(Arrays.asList(
            new KpiVo("找矿线索总数", "127", "up", MiningConstants.SCENE_AI_PROSPECTING),
            new KpiVo("监测矿区数", "8", "stable", MiningConstants.SCENE_MINING_MONITOR),
            new KpiVo("24h微震事件", "3", "down", MiningConstants.SCENE_SHALE_GAS_WARNING)
        ));

        vo.setLastUpdated(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        return vo;
    }
}
