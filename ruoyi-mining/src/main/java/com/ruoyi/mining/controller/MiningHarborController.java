package com.ruoyi.mining.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.mining.domain.MiningHarborConfig;
import com.ruoyi.mining.mapper.MiningHarborConfigMapper;
import com.ruoyi.mining.service.impl.HarborAuthService;

@RestController
@RequestMapping("/mining/harbor")
public class MiningHarborController extends BaseController
{
    private static final Logger log = LoggerFactory.getLogger(MiningHarborController.class);

    @Autowired
    private HarborAuthService harborAuthService;

    @Autowired
    private MiningHarborConfigMapper harborConfigMapper;

    @PreAuthorize("@ss.hasPermi('mining:harbor:login')")
    @GetMapping("/status")
    public AjaxResult status()
    {
        MiningHarborConfig latest = harborConfigMapper.selectLatest();
        Map<String, Object> data = new LinkedHashMap<>();
        if (latest != null)
        {
            data.put("authStatus", latest.getAuthStatus());
            data.put("registryUrl", latest.getRegistryUrl());
            data.put("username", latest.getUsername());
        }
        else
        {
            data.put("authStatus", "NOT_CONFIGURED");
            data.put("registryUrl", null);
            data.put("username", null);
        }
        return AjaxResult.success(data);
    }

    @PreAuthorize("@ss.hasPermi('mining:harbor:login')")
    @PostMapping({"/config", "/login"})
    public AjaxResult login(@RequestBody Map<String, String> body)
    {
        String registryUrl = body.get("registryUrl");
        String username = body.get("username");
        String password = body.get("password");
        String modelId = body.get("modelId");

        try
        {
            Map<String, Object> result = harborAuthService.login(registryUrl, username, password);
            if (modelId != null && !modelId.trim().isEmpty())
            {
                try
                {
                    Long mid = Long.parseLong(modelId);
                    Map<String, Object> deployResult = harborAuthService.autoStartDeploy(mid, username);
                    result.put("deployResult", deployResult);
                }
                catch (Exception e)
                {
                    log.warn("Auto-deploy failed for model {}: {}", modelId, e.getMessage());
                    result.put("deployWarning", e.getMessage());
                }
            }
            return AjaxResult.success("HARBOR_AUTH_SUCCESS", result);
        }
        catch (Exception e)
        {
            return AjaxResult.error("LOGIN_FAILED: " + e.getMessage());
        }
    }
}
