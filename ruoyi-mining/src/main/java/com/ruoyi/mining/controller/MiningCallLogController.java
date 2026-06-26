package com.ruoyi.mining.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.mining.domain.MiningModelCallLog;
import com.ruoyi.mining.service.IMiningModelCallLogService;

@RestController
@RequestMapping("/mining/model/call-log")
public class MiningCallLogController extends BaseController
{
    @Autowired
    private IMiningModelCallLogService callLogService;

    /** List call logs, optionally filtered */
    @PreAuthorize("@ss.hasPermi('mining:callLog:list')")
    @GetMapping("/list")
    public TableDataInfo list(MiningModelCallLog query)
    {
        startPage();
        List<MiningModelCallLog> list = callLogService.selectLogList(query);
        return getDataTable(list);
    }

    /** Get call log detail */
    @PreAuthorize("@ss.hasPermi('mining:callLog:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        MiningModelCallLog log = callLogService.selectById(id);
        return log != null ? success(log) : error("Call log not found: " + id);
    }
}
