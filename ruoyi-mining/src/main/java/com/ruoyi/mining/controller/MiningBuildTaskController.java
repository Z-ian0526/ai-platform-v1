package com.ruoyi.mining.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningModelBuildTask;
import com.ruoyi.mining.domain.MiningTask;
import com.ruoyi.mining.service.IMiningModelBuildTaskService;
import com.ruoyi.mining.service.IMiningTaskService;

/**
 * Build task query / detail / log / retry endpoints.
 */
@RestController
@RequestMapping("/mining/model/build")
public class MiningBuildTaskController extends BaseController
{
    @Autowired
    private IMiningModelBuildTaskService buildTaskService;

    @Autowired
    private IMiningTaskService miningTaskService;

    /** List build tasks, optionally filtered by modelId */
    @PreAuthorize("@ss.hasPermi('mining:model:tasks')")
    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) Long modelId)
    {
        startPage();
        List<MiningModelBuildTask> list;
        if (modelId != null)
        {
            list = buildTaskService.selectByModelId(modelId);
        }
        else
        {
            throw new RuntimeException("modelId is required for build task list");
        }
        return getDataTable(list);
    }

    /** Get build task detail */
    @PreAuthorize("@ss.hasPermi('mining:model:tasks')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        MiningModelBuildTask task = buildTaskService.selectById(id);
        return task != null ? success(task) : error("Build task not found: " + id);
    }

    /** Get build log (extracted from buildLog field) */
    @PreAuthorize("@ss.hasPermi('mining:model:tasks')")
    @GetMapping("/{id}/log")
    public AjaxResult getLog(@PathVariable Long id)
    {
        MiningModelBuildTask task = buildTaskService.selectById(id);
        if (task == null)
        {
            return error("Build task not found: " + id);
        }
        return success(task.getBuildLog());
    }

    /** Retry a failed build task */
    @PreAuthorize("@ss.hasPermi('mining:model:build')")
    @Log(title = "Build task retry", businessType = BusinessType.OTHER)
    @PostMapping("/{id}/retry")
    public AjaxResult retry(@PathVariable Long id)
    {
        MiningModelBuildTask task = buildTaskService.selectById(id);
        if (task == null)
        {
            return error("Build task not found: " + id);
        }
        if (!MiningConstants.BUILD_TASK_STATUS_FAILED.equals(task.getStatus()))
        {
            return error("Only failed build tasks can be retried, current status: " + task.getStatus());
        }

        // Reset build task to PENDING
        task.setStatus(MiningConstants.BUILD_TASK_STATUS_PENDING);
        task.setBuildLog(null);
        task.setFailReason(null);
        task.setStartedTime(null);
        task.setFinishedTime(null);
        buildTaskService.update(task);

        // Create a new generic task for worker consumption
        MiningTask newTask = miningTaskService.createTask(MiningConstants.TASK_IMAGE_BUILD,
                "BUILD_TASK", task.getId(), getUsername());

        return success(newTask);
    }
}
