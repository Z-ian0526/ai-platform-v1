package com.ruoyi.mining.service.impl;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.domain.MiningHarborConfig;
import com.ruoyi.mining.mapper.MiningHarborConfigMapper;
import com.ruoyi.mining.deploy.ModelBuildExecutor;
import com.ruoyi.mining.domain.MiningModel;
import com.ruoyi.mining.mapper.MiningModelMapper;
import com.ruoyi.mining.service.IMiningModelService;

@Service
public class HarborAuthService
{
    @Autowired
    private ModelBuildExecutor modelBuildExecutor;

    @Autowired
    private IMiningModelService miningModelService;

    @Autowired
    private MiningModelMapper modelMapper;

    @Autowired
    private DockerCommandExecutor dockerCommandExecutor;

    @Autowired
    private MiningHarborConfigMapper harborConfigMapper;

    public Map<String, Object> login(String registryUrl, String username, String password)
    {
        if (isBlank(registryUrl) || isBlank(username) || isBlank(password))
        {
            throw new ServiceException("registryUrl, username and password are required");
        }

        DockerCommandExecutor.CommandResult result = dockerCommandExecutor.execute(60,
                "docker", "login", registryUrl, "-u", username, "-p", password);
        String log = commandLog(result);
        if (result.getExitCode() != 0)
        {
            MiningHarborConfig failed = config(registryUrl, username, "LOGIN_FAILED");
            harborConfigMapper.insertMiningHarborConfig(failed);
            throw new ServiceException("LOGIN_FAILED: " + commandError(result) + "\n" + log);
        }

        MiningHarborConfig success = config(registryUrl, username, "HARBOR_AUTH_SUCCESS");
        harborConfigMapper.insertMiningHarborConfig(success);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("registryUrl", registryUrl);
        data.put("username", username);
        data.put("authStatus", "HARBOR_AUTH_SUCCESS");
        data.put("dockerLog", log);
        return data;
    }

    private MiningHarborConfig config(String registryUrl, String username, String status)
    {
        MiningHarborConfig config = new MiningHarborConfig();
        config.setRegistryUrl(registryUrl);
        config.setUsername(username);
        config.setAuthStatus(status);
        return config;
    }

    private String commandLog(DockerCommandExecutor.CommandResult command)
    {
        StringBuilder log = new StringBuilder();
        log.append("$ ").append(maskPassword(command.getCommand())).append('\n');
        log.append("exitCode: ").append(command.getExitCode()).append('\n');
        if (command.getStdout() != null && !command.getStdout().isEmpty())
        {
            log.append("stdout:\n").append(command.getStdout());
        }
        if (command.getStderr() != null && !command.getStderr().isEmpty())
        {
            log.append("stderr:\n").append(command.getStderr());
        }
        return log.toString();
    }

    private String maskPassword(String command)
    {
        if (command == null)
        {
            return "";
        }
        return command.replaceAll("(?i)(\\s-p\\s+)\\S+", "$1******");
    }

    private String commandError(DockerCommandExecutor.CommandResult command)
    {
        if (command.getStderr() != null && !command.getStderr().trim().isEmpty())
        {
            return command.getStderr().trim();
        }
        if (command.getStdout() != null && !command.getStdout().trim().isEmpty())
        {
            return command.getStdout().trim();
        }
        return "exitCode=" + command.getExitCode();
    }

    public Map<String, Object> autoStartDeploy(Long modelId, String username)
    {
        MiningModel model = modelMapper.selectMiningModelById(modelId);
        if (model == null)
        {
            throw new ServiceException("Model does not exist: " + modelId);
        }

        // Step 1: Build + push to Harbor (requires Harbor login, just succeeded)
        modelBuildExecutor.buildAndPush(modelId, model.getCurrentVersionId());

        // Step 2: Full deploy flow (no Harbor check)
        Map<String, Object> deployResult = miningModelService.deployNow(modelId, username);

        deployResult.put("buildPushStatus", "SUCCESS");
        return deployResult;
    }

    private boolean isBlank(String value)
    {
        return value == null || value.trim().isEmpty();
    }
}
