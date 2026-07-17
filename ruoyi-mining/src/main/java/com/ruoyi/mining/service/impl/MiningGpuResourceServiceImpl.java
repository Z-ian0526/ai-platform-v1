package com.ruoyi.mining.service.impl;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.domain.MiningGpuResource;
import com.ruoyi.mining.mapper.MiningGpuResourceMapper;
import com.ruoyi.mining.service.IMiningGpuResourceService;

/**
 * GPU 资源业务实现。
 * <p>
 * 负责维护平台 GPU 配置，并通过 nvidia-smi 自动发现本机 NVIDIA GPU。
 */
@Service
public class MiningGpuResourceServiceImpl implements IMiningGpuResourceService
{
    private static final Pattern NVIDIA_SMI_L_PATTERN = Pattern.compile("^GPU\\s+(\\d+):\\s+(.+?)\\s+\\(UUID:");

    @Autowired
    private MiningGpuResourceMapper resourceMapper;

    @Override
    public MiningGpuResource selectMiningGpuResourceById(Long id)
    {
        return resourceMapper.selectMiningGpuResourceById(id);
    }

    @Override
    public List<MiningGpuResource> selectMiningGpuResourceList(MiningGpuResource resource)
    {
        return resourceMapper.selectMiningGpuResourceList(resource);
    }

    @Override
    public List<MiningGpuResource> selectEnabledGpuResources()
    {
        MiningGpuResource query = new MiningGpuResource();
        query.setStatus("0");
        return resourceMapper.selectMiningGpuResourceList(query);
    }

    @Override
    public List<MiningGpuResource> detectAndSyncLocalGpuResources(String username)
    {
        List<MiningGpuResource> detected = detectLocalGpuResources();
        if (detected.isEmpty())
        {
            throw new ServiceException("未检测到本机 GPU，请确认服务器已安装 NVIDIA 驱动并可执行 nvidia-smi");
        }

        MiningGpuResource query = new MiningGpuResource();
        List<MiningGpuResource> existingResources = resourceMapper.selectMiningGpuResourceList(query);
        Set<String> usedGpuNos = new HashSet<>();
        int nextNo = 1;
        for (MiningGpuResource item : existingResources)
        {
            if (item.getGpuNo() != null && item.getGpuNo().matches("[0-9]+"))
            {
                usedGpuNos.add(item.getGpuNo());
                nextNo = Math.max(nextNo, Integer.parseInt(item.getGpuNo()) + 1);
            }
        }

        // 自动检测按 Docker 设备编号做幂等同步，避免重复点击检测按钮产生重复资源。
        for (MiningGpuResource detectedGpu : detected)
        {
            MiningGpuResource existing = resourceMapper.selectByDockerDeviceId(detectedGpu.getDockerDeviceId());
            if (existing != null)
            {
                existing.setGpuModel(detectedGpu.getGpuModel());
                existing.setGpuMemory(detectedGpu.getGpuMemory());
                existing.setUpdateBy(username);
                if (existing.getStatus() == null || existing.getStatus().isEmpty())
                {
                    existing.setStatus("0");
                }
                resourceMapper.updateMiningGpuResource(existing);
                continue;
            }

            String suggestedNo = suggestGpuNo(detectedGpu.getDockerDeviceId(), usedGpuNos, nextNo);
            usedGpuNos.add(suggestedNo);
            nextNo = Math.max(nextNo, Integer.parseInt(suggestedNo) + 1);
            detectedGpu.setGpuNo(suggestedNo);
            detectedGpu.setStatus("0");
            detectedGpu.setCreateBy(username);
            resourceMapper.insertMiningGpuResource(detectedGpu);
        }

        return resourceMapper.selectMiningGpuResourceList(query);
    }

    @Override
    public int insertMiningGpuResource(MiningGpuResource resource)
    {
        normalize(resource);
        ensureUnique(resource);
        if (resource.getStatus() == null || resource.getStatus().isEmpty())
        {
            resource.setStatus("0");
        }
        return resourceMapper.insertMiningGpuResource(resource);
    }

    @Override
    public int updateMiningGpuResource(MiningGpuResource resource)
    {
        if (resource.getId() == null)
        {
            throw new ServiceException("GPU 资源ID不能为空");
        }
        normalize(resource);
        ensureUnique(resource);
        return resourceMapper.updateMiningGpuResource(resource);
    }

    @Override
    public int deleteMiningGpuResourceByIds(Long[] ids)
    {
        return resourceMapper.deleteMiningGpuResourceByIds(ids);
    }

    private void normalize(MiningGpuResource resource)
    {
        resource.setGpuNo(trim(resource.getGpuNo()));
        resource.setGpuModel(trim(resource.getGpuModel()));
        resource.setGpuMemory(trim(resource.getGpuMemory()));
        resource.setDockerDeviceId(trim(resource.getDockerDeviceId()));
        if (resource.getGpuNo() == null || resource.getGpuNo().isEmpty())
        {
            throw new ServiceException("GPU 编号不能为空");
        }
        if (!resource.getGpuNo().matches("[0-9]+"))
        {
            throw new ServiceException("GPU 编号只能填写数字");
        }
        if (resource.getGpuModel() == null || resource.getGpuModel().isEmpty())
        {
            throw new ServiceException("GPU 型号不能为空");
        }
        if (resource.getDockerDeviceId() == null || resource.getDockerDeviceId().isEmpty())
        {
            throw new ServiceException("Docker 设备编号不能为空");
        }
        if (!resource.getDockerDeviceId().matches("[0-9]+"))
        {
            throw new ServiceException("Docker 设备编号只能填写数字");
        }
    }

    /**
     * 校验 GPU 编号和 Docker 设备编号的唯一性。
     */
    private void ensureUnique(MiningGpuResource resource)
    {
        MiningGpuResource sameNo = resourceMapper.selectByGpuNo(resource.getGpuNo());
        if (sameNo != null && !sameNo.getId().equals(resource.getId()))
        {
            throw new ServiceException("GPU 编号已存在");
        }
        MiningGpuResource sameDevice = resourceMapper.selectByDockerDeviceId(resource.getDockerDeviceId());
        if (sameDevice != null && !sameDevice.getId().equals(resource.getId()))
        {
            throw new ServiceException("Docker 设备编号已存在");
        }
    }

    private String trim(String value)
    {
        return value == null ? null : value.trim();
    }

    /**
     * 检测本机 GPU。
     * <p>
     * 优先使用 query-gpu 的 CSV 输出获取显存；如果环境不支持该参数，则回退到 nvidia-smi -L。
     */
    private List<MiningGpuResource> detectLocalGpuResources()
    {
        CommandResult queryResult = runCommand("nvidia-smi", "--query-gpu=index,name,memory.total", "--format=csv,noheader,nounits");
        List<MiningGpuResource> resources = parseQueryGpuOutput(queryResult.output);
        if (!resources.isEmpty())
        {
            return resources;
        }

        CommandResult listResult = runCommand("nvidia-smi", "-L");
        resources = parseListGpuOutput(listResult.output);
        if (!resources.isEmpty())
        {
            return resources;
        }

        String error = queryResult.output;
        if (error == null || error.trim().isEmpty())
        {
            error = listResult.output;
        }
        throw new ServiceException("GPU 自动检测失败：" + (error == null || error.trim().isEmpty() ? "nvidia-smi 无输出" : error.trim()));
    }

    /**
     * 执行 nvidia-smi 命令并合并标准输出、错误输出，便于把失败原因返回给前端。
     */
    private CommandResult runCommand(String... command)
    {
        Process process = null;
        StringBuilder output = new StringBuilder();
        try
        {
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectErrorStream(true);
            process = builder.start();
            boolean finished = process.waitFor(8, TimeUnit.SECONDS);
            if (!finished)
            {
                process.destroyForcibly();
                return new CommandResult(false, "nvidia-smi 执行超时");
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8)))
            {
                String line;
                while ((line = reader.readLine()) != null)
                {
                    output.append(line).append('\n');
                }
            }
            return new CommandResult(process.exitValue() == 0, output.toString());
        }
        catch (Exception e)
        {
            return new CommandResult(false, e.getMessage());
        }
        finally
        {
            if (process != null)
            {
                process.destroy();
            }
        }
    }

    /**
     * 解析 nvidia-smi --query-gpu=index,name,memory.total 的 CSV 输出。
     */
    private List<MiningGpuResource> parseQueryGpuOutput(String output)
    {
        List<MiningGpuResource> resources = new ArrayList<>();
        if (output == null)
        {
            return resources;
        }
        for (String line : output.split("\\r?\\n"))
        {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || !Character.isDigit(trimmed.charAt(0)))
            {
                continue;
            }
            String[] parts = trimmed.split(",", 3);
            if (parts.length < 2)
            {
                continue;
            }
            MiningGpuResource resource = new MiningGpuResource();
            resource.setDockerDeviceId(parts[0].trim());
            resource.setGpuModel(parts[1].trim());
            if (parts.length >= 3)
            {
                resource.setGpuMemory(formatMemory(parts[2].trim()));
            }
            resources.add(resource);
        }
        return resources;
    }

    /**
     * 解析 nvidia-smi -L 输出，适配无法读取 query-gpu 的低版本环境。
     */
    private List<MiningGpuResource> parseListGpuOutput(String output)
    {
        List<MiningGpuResource> resources = new ArrayList<>();
        if (output == null)
        {
            return resources;
        }
        for (String line : output.split("\\r?\\n"))
        {
            Matcher matcher = NVIDIA_SMI_L_PATTERN.matcher(line.trim());
            if (!matcher.find())
            {
                continue;
            }
            MiningGpuResource resource = new MiningGpuResource();
            resource.setDockerDeviceId(matcher.group(1));
            resource.setGpuModel(matcher.group(2).trim());
            resources.add(resource);
        }
        return resources;
    }

    /**
     * 将 nvidia-smi 输出的 MiB 显存换算为页面展示用的 G 单位。
     */
    private String formatMemory(String memoryMiB)
    {
        try
        {
            long mib = Long.parseLong(memoryMiB);
            double gib = mib / 1024.0;
            if (Math.abs(gib - Math.round(gib)) < 0.05)
            {
                return Math.round(gib) + "G";
            }
            return String.format(Locale.ROOT, "%.1fG", gib);
        }
        catch (NumberFormatException e)
        {
            return memoryMiB;
        }
    }

    /**
     * 根据 Docker 设备编号推荐平台 GPU 编号；编号冲突时顺延到下一个可用数字。
     */
    private String suggestGpuNo(String dockerDeviceId, Set<String> usedGpuNos, int nextNo)
    {
        if (dockerDeviceId != null && dockerDeviceId.matches("[0-9]+"))
        {
            String naturalNo = String.valueOf(Integer.parseInt(dockerDeviceId) + 1);
            if (!usedGpuNos.contains(naturalNo))
            {
                return naturalNo;
            }
        }
        while (usedGpuNos.contains(String.valueOf(nextNo)))
        {
            nextNo++;
        }
        return String.valueOf(nextNo);
    }

    /**
     * 命令执行结果。
     */
    private static class CommandResult
    {
        private final boolean success;
        private final String output;

        private CommandResult(boolean success, String output)
        {
            this.success = success;
            this.output = output;
        }
    }
}
