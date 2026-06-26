package com.ruoyi.mining.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.mining.domain.MiningModelDeploy;
import com.ruoyi.mining.domain.MiningTask;
import com.ruoyi.mining.domain.MiningTaskLog;
import com.ruoyi.mining.service.IMiningModelDeployService;
import com.ruoyi.mining.service.IMiningTaskLogService;
import com.ruoyi.mining.service.IMiningTaskService;

/**
 * Deploy record query / detail / log endpoints.
 */
@RestController
@RequestMapping("/mining/model/deploy")
public class MiningDeployController extends BaseController
{
    @Autowired
    private IMiningModelDeployService deployService;

    @Autowired
    private IMiningTaskService miningTaskService;

    @Autowired
    private IMiningTaskLogService miningTaskLogService;

    /** List deploy records, optionally filtered by modelId */
    @PreAuthorize("@ss.hasPermi('mining:model:tasks')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) Long modelId)
    {
        startPage();
        List<MiningModelDeploy> list;
        if (modelId != null)
        {
            list = deployService.listByModelId(modelId);
        }
        else
        {
            throw new RuntimeException("modelId is required for deploy list");
        }
        return getDataTable(list);
    }

    /** Get deploy record detail */
    @PreAuthorize("@ss.hasPermi('mining:model:tasks')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        MiningModelDeploy deploy = deployService.findById(id);
        return deploy != null ? success(deploy) : error("Deploy record not found: " + id);
    }

    /** Get deploy logs from the associated mining_task */
    @PreAuthorize("@ss.hasPermi('mining:model:tasks')")
    @GetMapping("/{id}/log")
    public AjaxResult getLog(@PathVariable Long id)
    {
        MiningModelDeploy deploy = deployService.findById(id);
        if (deploy == null)
        {
            return error("Deploy record not found: " + id);
        }

        // Find the latest MODEL_DEPLOY mining_task for this model
        MiningTask query = new MiningTask();
        query.setTaskType("MODEL_DEPLOY");
        query.setBizType("MODEL");
        query.setBizId(deploy.getModelId());
        List<MiningTask> tasks = miningTaskService.selectMiningTaskList(query);

        if (tasks == null || tasks.isEmpty())
        {
            return success("No deploy task log found");
        }

        // Return logs from the latest task
        MiningTask latestTask = tasks.get(0);
        List<MiningTaskLog> logs = miningTaskLogService.selectLogsByTaskId(latestTask.getId());

        StringBuilder sb = new StringBuilder();
        if (logs != null)
        {
            for (MiningTaskLog l : logs)
            {
                sb.append("[").append(l.getLogLevel()).append("] ");
                sb.append(l.getMessage()).append("\n");
            }
        }
        sb.append("\n--- Deploy Record ---\n");
        sb.append("Status: ").append(deploy.getDeployStatus()).append("\n");
        if (deploy.getServiceUrl() != null) sb.append("ServiceUrl: ").append(deploy.getServiceUrl()).append("\n");
        if (deploy.getFailReason() != null) sb.append("FailReason: ").append(deploy.getFailReason()).append("\n");

        return success(sb.toString());
    }
}

