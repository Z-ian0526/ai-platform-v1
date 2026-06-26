package com.ruoyi.mining.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.mining.domain.MiningDatasetScene;
import com.ruoyi.mining.service.IMiningDatasetSceneService;

@RestController
@RequestMapping("/mining/dataset/scene")
public class MiningDatasetSceneController extends BaseController
{
    @Autowired
    private IMiningDatasetSceneService sceneService;

    @PreAuthorize("@ss.hasPermi('mining:dataset:list')")
    @GetMapping("/list")
    public AjaxResult list()
    {
        return success(sceneService.listScenes());
    }

    @PreAuthorize("@ss.hasPermi('mining:datasetScene:add')")
    @PostMapping
    public AjaxResult add(@RequestBody MiningDatasetScene scene)
    {
        return success(sceneService.createScene(scene, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('mining:datasetScene:remove')")
    @DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long id)
    {
        return toAjax(sceneService.disableScene(id, getUsername()));
    }
}
