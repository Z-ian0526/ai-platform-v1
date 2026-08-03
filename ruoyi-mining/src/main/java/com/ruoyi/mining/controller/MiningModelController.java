package com.ruoyi.mining.controller;

import java.util.List;
import java.util.Map;
import com.alibaba.fastjson2.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.MediaType;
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
import com.ruoyi.mining.domain.MiningModel;
import com.ruoyi.mining.domain.MiningModelApiConfig;
import com.ruoyi.mining.domain.MiningModelImage;
import com.ruoyi.mining.domain.MiningModelIoTemplate;
import com.ruoyi.mining.service.IMiningModelApiConfigService;
import com.ruoyi.mining.service.IMiningModelIoTemplateService;
import com.ruoyi.mining.service.IMiningModelService;
import com.ruoyi.mining.service.impl.K8sModelDeployService;
import com.ruoyi.mining.service.impl.ModelApiTestService;

@RestController
@RequestMapping("/mining/model")
public class MiningModelController extends BaseController
{
    @Autowired
    private IMiningModelService miningModelService;

    @Autowired
    private IMiningModelApiConfigService miningModelApiConfigService;

    @Autowired
    private IMiningModelIoTemplateService miningModelIoTemplateService;

    @Autowired
    private ModelApiTestService modelApiTestService;

    @Autowired
    private K8sModelDeployService k8sModelDeployService;

    /** List models */
    @PreAuthorize("@ss.hasPermi('mining:model:list')")
    @GetMapping("/list")
    public TableDataInfo list(MiningModel miningModel)
    {
        startPage();
        List<MiningModel> list = miningModelService.selectMiningModelList(miningModel);
        return getDataTable(list);
    }

    /** Get model detail */
    @PreAuthorize("@ss.hasPermi('mining:model:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(miningModelService.selectMiningModelById(id));
    }

    @PreAuthorize("@ss.hasPermi('mining:model:query')")
    @PostMapping("/{id}/sync-status")
    public AjaxResult syncStatus(@PathVariable Long id)
    {
        return success(miningModelService.syncRuntimeStatus(id, false, getUsername()));
    }

    /** Upload/create model */
    @PreAuthorize("@ss.hasPermi('mining:model:upload')")
    @Log(title = "Model", businessType = BusinessType.INSERT)
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AjaxResult upload(@RequestParam String modelName,
            @RequestParam(required = false) String description,
            @RequestParam Long datasetSceneId,
            @RequestParam(required = false) String modelType,
            @RequestParam(required = false) String taskScene,
            @RequestParam(defaultValue = "1.0.0") String versionNo,
            @RequestParam(defaultValue = "8000") Integer containerPort,
            @RequestParam(defaultValue = "1") Double cpuLimit,
            @RequestParam(required = false) String memoryLimit,
            @RequestParam(defaultValue = "0") Integer gpuCount,
            @RequestParam(required = false) String gpuDeviceIds,
            @RequestParam(defaultValue = "/health") String healthCheckPath,
            @RequestParam(defaultValue = "/predict") String predictPath,
            @RequestParam(defaultValue = "POST") String predictMethod,
            @RequestParam(required = false) String predictHeaders,
            @RequestParam(required = false) String inputSchema,
            @RequestParam(required = false) String outputSchema,
            @RequestParam(defaultValue = "IMAGE_REF") String sourceType,
            @RequestParam(required = false) String imageRef,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(required = false) Long algorithmId,
            @RequestParam(required = false) Long trainingJobId)
    {
        return success(miningModelService.uploadModel(modelName, description, datasetSceneId, modelType, taskScene, versionNo,
                containerPort, cpuLimit, memoryLimit, gpuCount, gpuDeviceIds, healthCheckPath, predictPath, predictMethod,
                predictHeaders, inputSchema, outputSchema, sourceType, imageRef, file, algorithmId, trainingJobId, getUsername()));
    }

    /** Edit model */
    @PreAuthorize("@ss.hasPermi('mining:model:edit')")
    @Log(title = "Model", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MiningModel miningModel)
    {
        miningModel.setUpdateBy(getUsername());
        return toAjax(miningModelService.updateMiningModel(miningModel));
    }

    /** Delete model */
    @PreAuthorize("@ss.hasPermi('mining:model:remove')")
    @Log(title = "Model", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(miningModelService.deleteMiningModel(id));
    }

    /** Change status */
    @PreAuthorize("@ss.hasPermi('mining:model:edit')")
    @Log(title = "Model status", businessType = BusinessType.UPDATE)
    @PutMapping("/{id}/status")
    public AjaxResult changeStatus(@PathVariable Long id, @RequestParam String status)
    {
        miningModelService.changeStatus(id, status, getUsername());
        return success();
    }

    /** Test model API by calling the real configured service */
    @PreAuthorize("@ss.hasPermi('mining:model:apiTest')")
    @Log(title = "Model API test", businessType = BusinessType.OTHER)
    @PostMapping("/api/test")
    public AjaxResult apiTest(@RequestBody Map<String, Object> body)
    {
        Object modelIdObj = body.get("modelId");
        if (modelIdObj == null)
        {
            return error("modelId is required");
        }
        Long modelId = Long.valueOf(modelIdObj.toString());
        Object input = body.get("input");
        String inputJson = input instanceof String ? String.valueOf(input)
                : (input == null ? "{}" : JSON.toJSONString(input));
        return success(modelApiTestService.testModel(modelId, inputJson, getUsername()));
    }
    /** List images */
    @PreAuthorize("@ss.hasPermi('mining:model:query')")
    @GetMapping("/{id}/images")
    public AjaxResult listImages(@PathVariable Long id)
    {
        List<MiningModelImage> images = miningModelService.listImages(id);
        return success(images);
    }

    /** List container files readonly */
    @PreAuthorize("@ss.hasPermi('mining:model:query')")
    @GetMapping("/{id}/container/files")
    public AjaxResult listContainerFiles(@PathVariable Long id,
            @RequestParam(value = "path", required = false, defaultValue = "/") String path)
    {
        return success(miningModelService.listContainerFiles(id, path));
    }
    /** Get/update API config */
    @PreAuthorize("@ss.hasPermi('mining:model:query')")
    @GetMapping("/{id}/api-config")
    public AjaxResult getApiConfig(@PathVariable Long id)
    {
        return success(miningModelApiConfigService.getConfig(id));
    }

    @PreAuthorize("@ss.hasPermi('mining:model:edit')")
    @PutMapping("/{id}/api-config")
    public AjaxResult saveApiConfig(@PathVariable Long id, @RequestBody MiningModelApiConfig config)
    {
        config.setModelId(id);
        config.setCreateBy(getUsername());
        return toAjax(miningModelApiConfigService.saveOrUpdate(config));
    }

    /** Get/update IO template */
    @PreAuthorize("@ss.hasPermi('mining:model:query')")
    @GetMapping("/{id}/io-template")
    public AjaxResult getIoTemplate(@PathVariable Long id)
    {
        return success(miningModelIoTemplateService.getTemplate(id));
    }

    @PreAuthorize("@ss.hasPermi('mining:model:edit')")
    @PutMapping("/{id}/io-template")
    public AjaxResult saveIoTemplate(@PathVariable Long id, @RequestBody MiningModelIoTemplate template)
    {
        template.setModelId(id);
        return toAjax(miningModelIoTemplateService.saveOrUpdate(template));
    }

    @PreAuthorize("@ss.hasPermi('mining:model:edit')")
    @PostMapping("/{id}/io-template/detect")
    public AjaxResult detectIoTemplate(@PathVariable Long id)
    {
        return success(miningModelService.detectIoTemplate(id, getUsername()));
    }

    /** Deploy/Undeploy/Redeploy task endpoints */
    @PreAuthorize("@ss.hasPermi('mining:model:deploy')")
    @PostMapping("/{id}/deploy")
    public AjaxResult deploy(@PathVariable Long id)
    {
        try
        {
            return AjaxResult.success("部署成功", miningModelService.deployNow(id, getUsername()));
        }
        catch (Exception e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    @PreAuthorize("@ss.hasPermi('mining:model:undeploy')")
    @PostMapping("/{id}/undeploy")
    public AjaxResult undeploy(@PathVariable Long id)
    {
        return success(miningModelService.createUndeployTask(id, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('mining:model:redeploy')")
    @PostMapping("/{id}/redeploy")
    public AjaxResult redeploy(@PathVariable Long id)
    {
        try
        {
            return AjaxResult.success("部署成功", miningModelService.redeployNow(id, getUsername()));
        }
        catch (Exception e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    @PreAuthorize("@ss.hasPermi('mining:model:undeploy')")
    @PostMapping("/{id}/stop")
    public AjaxResult stop(@PathVariable Long id)
    {
        try
        {
            return AjaxResult.success("停止成功", miningModelService.stopNow(id, getUsername()));
        }
        catch (Exception e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    @PreAuthorize("@ss.hasPermi('mining:model:redeploy')")
    @PostMapping("/{id}/start")
    public AjaxResult start(@PathVariable Long id)
    {
        try
        {
            return AjaxResult.success("启动成功", miningModelService.startNow(id, getUsername()));
        }
        catch (Exception e)
        {
            return AjaxResult.error(e.getMessage());
        }
    }

    @PreAuthorize("@ss.hasPermi('mining:model:deploy')")
    @PostMapping("/{id}/k8s/manifest")
    public AjaxResult k8sManifest(@PathVariable Long id,
            @RequestBody(required = false) K8sModelDeployService.K8sDeployOptions options)
    {
        if (options == null)
        {
            options = new K8sModelDeployService.K8sDeployOptions();
        }
        MiningModel model = miningModelService.selectMiningModelById(id);
        if (model == null)
        {
            return AjaxResult.error("Model does not exist");
        }
        return AjaxResult.success("K8s manifest generated",
                k8sModelDeployService.generateManifests(model, options));
    }

}


