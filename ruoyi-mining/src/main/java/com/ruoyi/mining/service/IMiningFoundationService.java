package com.ruoyi.mining.service;

import java.util.List;
import com.ruoyi.mining.domain.vo.MiningHomeSummaryVo;
import com.ruoyi.mining.domain.vo.MiningSceneCardVo;

/**
 * 矿产监管基础信息服务。
 *
 * @author ruoyi
 */
public interface IMiningFoundationService
{
    /**
     * 查询首页总览。
     *
     * @return 首页总览
     */
    public MiningHomeSummaryVo selectHomeSummary();

    /**
     * 查询固定场景入口。
     *
     * @return 场景入口列表
     */
    public List<MiningSceneCardVo> selectSceneCards();
}
