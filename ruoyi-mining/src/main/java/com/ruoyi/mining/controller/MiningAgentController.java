package com.ruoyi.mining.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.mining.service.IMiningAgentService;

/**
 * 智能体集群页面 Controller。
 * 简化版：仅保留 /overview 接口。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/mining/agent")
public class MiningAgentController extends BaseController
{
    @Autowired
    private IMiningAgentService miningAgentService;

    /**
     * 查询智能体集群总览（Hero 区 KPI + 场景状态）。
     */
    @PreAuthorize("@ss.hasPermi('mining:agent:view')")
    @GetMapping("/overview")
    public AjaxResult overview()
    {
        return success(miningAgentService.selectAgentOverview());
    }
}
