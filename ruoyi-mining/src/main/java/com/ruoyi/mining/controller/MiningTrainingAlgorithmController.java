package com.ruoyi.mining.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.mining.domain.MiningTrainingAlgorithm;
import com.ruoyi.mining.domain.MiningTrainingJob;
import com.ruoyi.mining.service.IMiningTrainingAlgorithmService;
import com.ruoyi.mining.service.IMiningTrainingJobService;

@RestController
@RequestMapping("/mining/training")
public class MiningTrainingAlgorithmController extends BaseController
{
    @Autowired
    private IMiningTrainingAlgorithmService algorithmService;

    @Autowired
    private IMiningTrainingJobService jobService;

    @PreAuthorize("@ss.hasPermi('mining:training:algorithm:list')")
    @GetMapping("/algorithm/list")
    public TableDataInfo list(MiningTrainingAlgorithm algorithm)
    {
        startPage();
        List<MiningTrainingAlgorithm> list = algorithmService.selectMiningTrainingAlgorithmList(algorithm);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('mining:training:algorithm:query')")
    @GetMapping("/algorithm/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(algorithmService.selectMiningTrainingAlgorithmById(id));
    }

    @PreAuthorize("@ss.hasPermi('mining:training:algorithm:upload')")
    @Log(title = "Training algorithm upload", businessType = BusinessType.INSERT)
    @PostMapping(value = "/algorithm/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AjaxResult upload(@RequestParam String algorithmName,
            @RequestParam(required = false) String algorithmCode,
            @RequestParam Long datasetSceneId,
            @RequestParam(required = false) String algorithmType,
            @RequestParam(required = false) String datasetType,
            @RequestParam(required = false) String framework,
            @RequestParam(required = false) String versionNo,
            @RequestParam(required = false) String entrypoint,
            @RequestParam(required = false) String defaultParamsJson,
            @RequestParam(required = false) String description,
            @RequestParam("file") MultipartFile file)
    {
        return success(algorithmService.uploadAlgorithm(algorithmName, algorithmCode, datasetSceneId, algorithmType,
                datasetType, framework, versionNo, entrypoint, defaultParamsJson, description, file, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('mining:training:algorithm:edit')")
    @Log(title = "Training algorithm edit", businessType = BusinessType.UPDATE)
    @PutMapping("/algorithm")
    public AjaxResult edit(@RequestBody MiningTrainingAlgorithm algorithm)
    {
        algorithm.setUpdateBy(getUsername());
        return toAjax(algorithmService.updateMiningTrainingAlgorithm(algorithm));
    }

    @PreAuthorize("@ss.hasPermi('mining:training:algorithm:edit')")
    @PutMapping("/algorithm/{id}/status")
    public AjaxResult changeStatus(@PathVariable Long id, @RequestParam String status)
    {
        return toAjax(algorithmService.changeStatus(id, status, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('mining:training:algorithm:remove')")
    @Log(title = "Training algorithm delete", businessType = BusinessType.DELETE)
    @DeleteMapping("/algorithm/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(algorithmService.deleteMiningTrainingAlgorithmById(id));
    }

    @PreAuthorize("@ss.hasPermi('mining:training:job:list')")
    @GetMapping("/job/list")
    public TableDataInfo listJobs(MiningTrainingJob job)
    {
        startPage();
        List<MiningTrainingJob> list = jobService.selectMiningTrainingJobList(job);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('mining:training:job:query')")
    @GetMapping("/job/{id}")
    public AjaxResult getJob(@PathVariable Long id)
    {
        return success(jobService.selectMiningTrainingJobById(id));
    }

    @PreAuthorize("@ss.hasPermi('mining:training:job:add')")
    @Log(title = "Training job submit", businessType = BusinessType.INSERT)
    @PostMapping("/job")
    public AjaxResult submitJob(@RequestBody MiningTrainingJob job)
    {
        return success(jobService.createTrainingJob(job, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('mining:training:job:add')")
    @Log(title = "Training job restart", businessType = BusinessType.INSERT)
    @PostMapping("/job/{id}/restart")
    public AjaxResult restartJob(@PathVariable Long id)
    {
        return success(jobService.restartTrainingJob(id, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('mining:training:job:edit')")
    @Log(title = "Training job cancel", businessType = BusinessType.UPDATE)
    @PostMapping("/job/{id}/cancel")
    public AjaxResult cancelJob(@PathVariable Long id)
    {
        return toAjax(jobService.cancelTrainingJob(id, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('mining:training:job:query')")
    @GetMapping("/job/{id}/resources")
    public AjaxResult jobResources(@PathVariable Long id)
    {
        return success(jobService.selectJobResources(id));
    }

    @PreAuthorize("@ss.hasPermi('mining:training:job:query')")
    @GetMapping("/job/{id}/container/files")
    public AjaxResult jobContainerFiles(@PathVariable Long id,
            @RequestParam(defaultValue = "/") String path)
    {
        return success(jobService.listContainerFiles(id, path));
    }

    @PreAuthorize("@ss.hasPermi('mining:training:job:edit')")
    @Log(title = "Training artifact upload", businessType = BusinessType.UPDATE)
    @PostMapping("/job/{id}/artifact/upload")
    public AjaxResult uploadJobArtifact(@PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean force)
    {
        return success(jobService.uploadTrainingArtifact(id, force, getUsername()));
    }
    @PreAuthorize("@ss.hasPermi('mining:training:job:edit')")
    @Log(title = "Training job cleanup", businessType = BusinessType.UPDATE)
    @PostMapping("/job/{id}/cleanup")
    public AjaxResult cleanupJob(@PathVariable Long id)
    {
        return toAjax(jobService.cleanupTrainingJob(id, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('mining:training:job:edit')")
    @Log(title = "Training job delete", businessType = BusinessType.DELETE)
    @DeleteMapping("/job/{id}")
    public AjaxResult deleteJob(@PathVariable Long id)
    {
        return toAjax(jobService.deleteTrainingJob(id, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('mining:training:job:query')")
    @GetMapping("/job/{id}/logs")
    public AjaxResult jobLogs(@PathVariable Long id)
    {
        return success(jobService.selectJobLogs(id));
    }
}

