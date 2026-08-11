package com.ruoyi.mining.training.manifest;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;

@Component
public class AlgorithmPackageValidator
{
    @Autowired
    private AlgorithmManifestParser manifestParser;

    public AlgorithmManifest validate(MultipartFile file, String formEntrypoint)
    {
        byte[] bytes = readBytes(file);
        ZipInspection inspection = inspectZip(bytes);
        AlgorithmManifest manifest = manifestParser.parseStrict(file);
        String entrypoint = !StringUtils.isEmpty(manifest.getEntrypoint()) ? manifest.getEntrypoint() : formEntrypoint;
        validateManifestContract(manifest, inspection, entrypoint);
        validateEntrypoint(inspection.fileEntries, entrypoint);
        return manifest;
    }

    private byte[] readBytes(MultipartFile file)
    {
        try
        {
            return file.getBytes();
        }
        catch (Exception e)
        {
            throw new ServiceException("算法包读取失败：" + e.getMessage());
        }
    }

    private ZipInspection inspectZip(byte[] bytes)
    {
        ZipInspection inspection = new ZipInspection();
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8))
        {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null)
            {
                String name = normalizeEntryName(entry.getName());
                validateEntryPath(name, entry.getName());
                if (!entry.isDirectory())
                {
                    inspection.hasFile = true;
                    inspection.fileEntries.add(name);
                    validateRuntimeDirectoryPayload(name);
                }
                if ("training-manifest.json".equals(name))
                {
                    validateJsonManifest(zip.readAllBytes());
                }
                else if ("algorithm.yaml".equals(name) || "algorithm.yml".equals(name))
                {
                    inspection.hasAlgorithmYaml = true;
                    validateYamlManifest(new String(zip.readAllBytes(), StandardCharsets.UTF_8));
                }
                zip.closeEntry();
            }
        }
        catch (ServiceException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new ServiceException("算法包必须是可读取的 .zip 文件：" + e.getMessage());
        }
        if (!inspection.hasFile)
        {
            throw new ServiceException("算法包不能为空，请上传包含训练入口脚本的 zip 包");
        }
        return inspection;
    }

    private void validateManifestContract(AlgorithmManifest manifest, ZipInspection inspection, String entrypoint)
    {
        if (StringUtils.isEmpty(entrypoint))
        {
            throw new ServiceException("算法包必须提供入口命令，请在表单或 algorithm.yaml 中声明 entrypoint，例如：python train.py");
        }
        if (!StringUtils.isEmpty(manifest.getDataDir()) && !"/workspace/data".equals(manifest.getDataDir()))
        {
            throw new ServiceException("runtimeContract.dataDir 必须是 /workspace/data，当前为：" + manifest.getDataDir());
        }
        if (!StringUtils.isEmpty(manifest.getOutputDir()) && !"/workspace/output".equals(manifest.getOutputDir()))
        {
            throw new ServiceException("runtimeContract.outputDir 必须是 /workspace/output，当前为：" + manifest.getOutputDir());
        }
        if (inspection.hasAlgorithmYaml && manifest.getModelPatterns().isEmpty())
        {
            throw new ServiceException("algorithm.yaml 应声明 outputs.required 或 modelPatterns，用于训练完成后定位模型产物");
        }
    }

    private void validateJsonManifest(byte[] bytes)
    {
        try
        {
            JSONObject.parseObject(new String(bytes, StandardCharsets.UTF_8));
        }
        catch (Exception e)
        {
            throw new ServiceException("training-manifest.json 格式错误：" + e.getMessage());
        }
    }

    private void validateYamlManifest(String text)
    {
        int lineNo = 0;
        for (String raw : text.split("\\R"))
        {
            lineNo++;
            String line = raw.stripTrailing();
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#"))
            {
                continue;
            }
            if (!line.startsWith(" ") && (trimmed.endsWith(":") || trimmed.contains(":")))
            {
                continue;
            }
            if (line.startsWith(" ") && (trimmed.startsWith("- ") || trimmed.contains(":")))
            {
                continue;
            }
            throw new ServiceException("algorithm.yaml 格式错误：第 " + lineNo + " 行无法识别：" + trimmed);
        }
    }

    private String normalizeEntryName(String rawName)
    {
        String name = rawName == null ? "" : rawName.replace("\\", "/").trim();
        while (name.startsWith("./"))
        {
            name = name.substring(2);
        }
        while (name.endsWith("/") && name.length() > 1)
        {
            name = name.substring(0, name.length() - 1);
        }
        return name;
    }

    private void validateEntryPath(String name, String rawName)
    {
        if (StringUtils.isEmpty(name) || name.startsWith("/") || name.startsWith("\\")
                || name.matches("^[A-Za-z]:.*"))
        {
            throw new ServiceException("算法包包含非法路径：" + rawName);
        }
        for (String part : name.split("/"))
        {
            if ("..".equals(part))
            {
                throw new ServiceException("算法包包含非法路径：" + rawName);
            }
        }
    }

    private void validateRuntimeDirectoryPayload(String name)
    {
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.startsWith("data/") || lower.startsWith("output/"))
        {
            throw new ServiceException("算法包不应内置 data/ 或 output/ 文件。训练时平台会挂载 /workspace/data，产物必须写入 /workspace/output。");
        }
    }

    private void validateEntrypoint(Set<String> fileEntries, String entrypoint)
    {
        String script = resolvePythonScript(entrypoint);
        if (StringUtils.isEmpty(script))
        {
            return;
        }
        if (!fileEntries.contains(script))
        {
            throw new ServiceException("入口脚本不存在：" + script + "，请检查入口命令或 zip 包结构");
        }
    }

    private String resolvePythonScript(String entrypoint)
    {
        if (StringUtils.isEmpty(entrypoint))
        {
            return null;
        }
        String[] parts = entrypoint.trim().split("\\s+");
        if (parts.length < 2 || !isPythonCommand(parts[0]))
        {
            return null;
        }
        for (int i = 1; i < parts.length; i++)
        {
            String token = unquote(parts[i]);
            if ("-m".equals(token))
            {
                return null;
            }
            if (token.endsWith(".py"))
            {
                return normalizeEntryName(token);
            }
        }
        return null;
    }

    private boolean isPythonCommand(String command)
    {
        String value = unquote(command).toLowerCase(Locale.ROOT);
        return "python".equals(value) || "python3".equals(value) || value.matches("python\\d+(\\.\\d+)?");
    }

    private String unquote(String value)
    {
        String text = value == null ? "" : value.trim();
        if ((text.startsWith("\"") && text.endsWith("\"")) || (text.startsWith("'") && text.endsWith("'")))
        {
            text = text.substring(1, text.length() - 1);
        }
        return text;
    }

    private static class ZipInspection
    {
        private boolean hasFile;
        private boolean hasAlgorithmYaml;
        private final Set<String> fileEntries = new HashSet<>();
    }
}
