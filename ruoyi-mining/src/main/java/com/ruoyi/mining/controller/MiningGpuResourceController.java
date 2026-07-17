package com.ruoyi.mining.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import java.util.Collections;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.mining.domain.MiningGpuResource;
import com.ruoyi.mining.service.IMiningGpuResourceService;

/**
 * GPU 资源管理接口。
 * <p>
 * 面向系统配置页维护可用 GPU，同时为模型上传和部署流程提供可选 GPU 列表。
 */
@RestController
@RequestMapping("/system/gpu")
public class MiningGpuResourceController extends BaseController
{
    @Autowired
    private IMiningGpuResourceService resourceService;

    /**
     * 分页查询 GPU 资源列表。
     */
    @PreAuthorize("@ss.hasPermi('system:gpu:list')")
    @GetMapping("/list")
    public TableDataInfo list(MiningGpuResource resource)
    {
        startPage();
        List<MiningGpuResource> list = resourceService.selectMiningGpuResourceList(resource);
        return getDataTable(list);
    }

    /**
     * 查询当前启用的 GPU 资源。
     * <p>
     * 模型上传页也会调用该接口，因此数据库未初始化时返回空列表，避免影响页面主流程。
     */
    @PreAuthorize("@ss.hasPermi('system:gpu:list') or @ss.hasPermi('mining:model:upload')")
    @GetMapping("/enabled")
    public AjaxResult enabled()
    {
        try
        {
            return success(resourceService.selectEnabledGpuResources());
        }
        catch (BadSqlGrammarException e)
        {
            AjaxResult result = success(Collections.emptyList());
            result.put("msg", "GPU资源表未初始化，请先执行 sql/ai_platform_full_postgresql.sql");
            return result;
        }
    }

    /**
     * 自动检测本机 NVIDIA GPU，并同步到 GPU 资源表。
     */
    @PreAuthorize("@ss.hasPermi('system:gpu:add') or @ss.hasPermi('system:gpu:edit')")
    @Log(title = "GPU资源", businessType = BusinessType.UPDATE)
    @PostMapping("/detect")
    public AjaxResult detect()
    {
        return success(resourceService.detectAndSyncLocalGpuResources(getUsername()));
    }

    /**
     * 查询单个 GPU 资源详情。
     */
    @PreAuthorize("@ss.hasPermi('system:gpu:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(resourceService.selectMiningGpuResourceById(id));
    }

    /**
     * 新增 GPU 资源。
     */
    @PreAuthorize("@ss.hasPermi('system:gpu:add')")
    @Log(title = "GPU资源", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MiningGpuResource resource)
    {
        resource.setCreateBy(getUsername());
        return toAjax(resourceService.insertMiningGpuResource(resource));
    }

    /**
     * 修改 GPU 资源。
     */
    @PreAuthorize("@ss.hasPermi('system:gpu:edit')")
    @Log(title = "GPU资源", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MiningGpuResource resource)
    {
        resource.setUpdateBy(getUsername());
        return toAjax(resourceService.updateMiningGpuResource(resource));
    }

    /**
     * 批量删除 GPU 资源。
     */
    @PreAuthorize("@ss.hasPermi('system:gpu:remove')")
    @Log(title = "GPU资源", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(resourceService.deleteMiningGpuResourceByIds(ids));
    }
}
