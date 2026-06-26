package com.ruoyi.mining.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.mining.service.IMiningFoundationService;

/**
 * 场景入口。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/mining/scenario")
public class MiningScenarioController extends BaseController
{
    @Autowired
    private IMiningFoundationService miningFoundationService;

    /**
     * 查询固定场景卡片。
     */
    @PreAuthorize("@ss.hasPermi('mining:scenario:list')")
    @GetMapping("/cards")
    public AjaxResult cards()
    {
        return success(miningFoundationService.selectSceneCards());
    }

}
