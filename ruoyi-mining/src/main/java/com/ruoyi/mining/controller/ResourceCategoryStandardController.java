package com.ruoyi.mining.controller;

import org.springframework.beans.factory.annotation.Autowired;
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
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.mining.domain.ResourceCategoryStandard;
import com.ruoyi.mining.service.IResourceCategoryStandardService;

@RestController
@RequestMapping("/resource/category-standard")
public class ResourceCategoryStandardController extends BaseController
{
    @Autowired
    private IResourceCategoryStandardService standardService;

    @PreAuthorize("@ss.hasPermi('resource:categoryStandard:list') or @ss.hasPermi('mining:dataset:list') or @ss.hasPermi('mining:model:list')")
    @GetMapping("/list")
    public AjaxResult list(ResourceCategoryStandard standard)
    {
        return success(standardService.selectResourceCategoryStandardList(standard));
    }

    @PreAuthorize("@ss.hasPermi('resource:categoryStandard:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id)
    {
        return success(standardService.selectResourceCategoryStandardById(id));
    }

    @PreAuthorize("@ss.hasPermi('resource:categoryStandard:add')")
    @Log(title = "资源分类标准", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody ResourceCategoryStandard standard)
    {
        return toAjax(standardService.insertResourceCategoryStandard(standard, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('resource:categoryStandard:edit')")
    @Log(title = "资源分类标准", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody ResourceCategoryStandard standard)
    {
        return toAjax(standardService.updateResourceCategoryStandard(standard, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('resource:categoryStandard:remove')")
    @Log(title = "资源分类标准", businessType = BusinessType.DELETE)
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id, @RequestParam String categoryType)
    {
        return toAjax(standardService.deleteResourceCategoryStandardById(id, categoryType, getUsername()));
    }
}

