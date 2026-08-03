package com.ruoyi.mining.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.mining.deploy.ModelImageArchiveValidator;

@RestController
@RequestMapping("/mining/model/image-archive")
public class MiningModelImageArchiveController extends BaseController
{
    @Autowired
    private ModelImageArchiveValidator modelImageArchiveValidator;

    @PreAuthorize("@ss.hasPermi('mining:model:upload')")
    @PostMapping(value = "/validate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AjaxResult validate(@RequestParam(defaultValue = "8000") Integer containerPort,
            @RequestParam(value = "file") MultipartFile file)
    {
        return success(modelImageArchiveValidator.validate(file, containerPort));
    }
}
