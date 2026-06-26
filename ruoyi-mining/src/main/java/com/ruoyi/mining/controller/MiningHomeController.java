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
 * 平台首页总览。
 *
 * @author ruoyi
 */
@RestController
@RequestMapping("/mining/home")
public class MiningHomeController extends BaseController
{
    @Autowired
    private IMiningFoundationService miningFoundationService;

    /**
     * 查询首页总览。
     */
    @PreAuthorize("@ss.hasPermi('mining:home:view')")
    @GetMapping("/summary")
    public AjaxResult summary()
    {
        return success(miningFoundationService.selectHomeSummary());
    }
}
