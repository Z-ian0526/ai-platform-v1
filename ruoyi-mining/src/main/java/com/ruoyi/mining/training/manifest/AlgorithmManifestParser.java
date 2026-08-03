package com.ruoyi.mining.training.manifest;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.utils.StringUtils;

@Component
public class AlgorithmManifestParser
{
    public AlgorithmManifest parse(MultipartFile file)
    {
        try
        {
            byte[] bytes = file.getBytes();
            AlgorithmManifest yamlManifest = null;
            try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(bytes), StandardCharsets.UTF_8))
            {
                ZipEntry entry;
                while ((entry = zip.getNextEntry()) != null)
                {
                    String name = entry.getName().replace("\\", "/");
                    if (entry.isDirectory())
                    {
                        continue;
                    }
                    if ("training-manifest.json".equals(name))
                    {
                        return parseJson(new String(zip.readAllBytes(), StandardCharsets.UTF_8));
                    }
                    if ("algorithm.yaml".equals(name) || "algorithm.yml".equals(name))
                    {
                        yamlManifest = parseText(new String(zip.readAllBytes(), StandardCharsets.UTF_8));
                    }
                }
            }
            if (yamlManifest != null)
            {
                return yamlManifest;
            }
        }
        catch (Exception ignored)
        {
        }
        return new AlgorithmManifest();
    }

    private AlgorithmManifest parseJson(String text)
    {
        JSONObject json = JSONObject.parseObject(text);
        AlgorithmManifest manifest = new AlgorithmManifest();
        manifest.setName(json.getString("name"));
        manifest.setTaskType(normalize(json.getString("taskType")));
        manifest.setFramework(normalize(json.getString("framework")));
        manifest.setEntrypoint(json.getString("entrypoint"));
        manifest.setRuntimeProfile(normalize(json.getString("runtimeProfile")));
        manifest.setBaseImage(json.getString("baseImage"));
        manifest.setPythonVersion(json.getString("pythonVersion"));
        JSONObject inference = json.getJSONObject("inference");
        if (inference != null)
        {
            manifest.setInferenceConfigJson(inference.toJSONString());
        }
        addArray(manifest.getAcceptedFormats(), json.getJSONArray("acceptedFormats"), true);
        addArray(manifest.getModelPatterns(), json.getJSONArray("modelPatterns"), false);
        addArray(manifest.getMetricsPatterns(), json.getJSONArray("metricsPatterns"), false);
        addArray(manifest.getSystemPackages(), json.getJSONArray("systemPackages"), false);
        addArray(manifest.getSmokeImports(), json.getJSONArray("smokeImports"), false);
        fillDefaults(manifest);
        return manifest;
    }

    private AlgorithmManifest parseText(String text)
    {
        AlgorithmManifest manifest = new AlgorithmManifest();
        String section = "";
        for (String raw : text.split("\\R"))
        {
            String line = raw.stripTrailing();
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#"))
            {
                continue;
            }
            if (!line.startsWith(" ") && trimmed.endsWith(":"))
            {
                section = trimmed.substring(0, trimmed.length() - 1);
                continue;
            }
            if (!line.startsWith(" ") && trimmed.contains(":"))
            {
                readTopLevel(manifest, trimmed);
                section = "";
                continue;
            }
            if (trimmed.startsWith("- "))
            {
                readListItem(manifest, section, value(trimmed.substring(2)));
            }
        }
        JSONObject inference = parseInferenceText(text);
        if (!inference.isEmpty())
        {
            manifest.setInferenceConfigJson(inference.toJSONString());
        }
        fillDefaults(manifest);
        return manifest;
    }

    private JSONObject parseInferenceText(String text)
    {
        JSONObject inference = new JSONObject();
        boolean inInference = false;
        String objectKey = null;
        String listKey = null;
        for (String raw : text.split("\\R"))
        {
            String line = raw.stripTrailing();
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#"))
            {
                continue;
            }
            int indent = leadingSpaces(line);
            if (indent == 0)
            {
                inInference = "inference:".equals(trimmed);
                objectKey = null;
                listKey = null;
                continue;
            }
            if (!inInference)
            {
                continue;
            }
            if (indent == 2 && trimmed.contains(":"))
            {
                int idx = trimmed.indexOf(':');
                String key = trimmed.substring(0, idx).trim();
                String val = value(trimmed.substring(idx + 1));
                if (StringUtils.isEmpty(val))
                {
                    objectKey = key;
                    listKey = null;
                    inference.putIfAbsent(objectKey, new JSONObject());
                }
                else
                {
                    inference.put(key, val);
                    objectKey = null;
                    listKey = null;
                }
                continue;
            }
            if (indent == 4 && objectKey != null && trimmed.contains(":"))
            {
                JSONObject child = inference.getJSONObject(objectKey);
                int idx = trimmed.indexOf(':');
                String key = trimmed.substring(0, idx).trim();
                String val = value(trimmed.substring(idx + 1));
                if (StringUtils.isEmpty(val))
                {
                    listKey = key;
                    child.putIfAbsent(listKey, new JSONArray());
                }
                else
                {
                    child.put(key, val);
                    listKey = null;
                }
                continue;
            }
            if (indent >= 6 && objectKey != null && listKey != null && trimmed.startsWith("- "))
            {
                inference.getJSONObject(objectKey).getJSONArray(listKey).add(value(trimmed.substring(2)));
            }
        }
        return inference;
    }

    private int leadingSpaces(String value)
    {
        int count = 0;
        while (count < value.length() && value.charAt(count) == ' ')
        {
            count++;
        }
        return count;
    }

    private void readTopLevel(AlgorithmManifest manifest, String trimmed)
    {
        int idx = trimmed.indexOf(':');
        String key = trimmed.substring(0, idx).trim();
        String val = value(trimmed.substring(idx + 1));
        switch (key)
        {
            case "name": manifest.setName(val); break;
            case "taskType": manifest.setTaskType(normalize(val)); break;
            case "framework": manifest.setFramework(normalize(val)); break;
            case "entrypoint": manifest.setEntrypoint(val); break;
            case "runtimeProfile": manifest.setRuntimeProfile(normalize(val)); break;
            case "baseImage": manifest.setBaseImage(val); break;
            case "pythonVersion": manifest.setPythonVersion(val); break;
            default: break;
        }
    }

    private void readListItem(AlgorithmManifest manifest, String section, String item)
    {
        if ("acceptedFormats".equals(section)) manifest.getAcceptedFormats().add(normalize(item));
        else if ("modelPatterns".equals(section)) manifest.getModelPatterns().add(item);
        else if ("metricsPatterns".equals(section)) manifest.getMetricsPatterns().add(item);
        else if ("systemPackages".equals(section)) manifest.getSystemPackages().add(item);
        else if ("smokeImports".equals(section)) manifest.getSmokeImports().add(item);
    }

    private void fillDefaults(AlgorithmManifest manifest)
    {
        if (manifest.getAcceptedFormats().isEmpty() && !StringUtils.isEmpty(manifest.getTaskType()))
        {
            if ("OBJECT_DETECTION".equalsIgnoreCase(manifest.getTaskType()))
            {
                manifest.getAcceptedFormats().add("YOLO_DETECT");
                manifest.getAcceptedFormats().add("COCO_DETECT");
            }
        }
        if (!manifest.getModelPatterns().contains("best.pt"))
        {
            manifest.getModelPatterns().add("best.pt");
            manifest.getModelPatterns().add("runs/**/weights/best.pt");
        }
        if (!manifest.getMetricsPatterns().contains("metrics.json"))
        {
            manifest.getMetricsPatterns().add("metrics.json");
        }
    }

    private void addArray(List<String> target, JSONArray values, boolean normalize)
    {
        if (values == null) return;
        for (Object value : values)
        {
            if (value != null)
            {
                String text = String.valueOf(value);
                target.add(normalize ? normalize(text) : text);
            }
        }
    }

    private String value(String value)
    {
        String v = value.trim();
        if ((v.startsWith("\"") && v.endsWith("\"")) || (v.startsWith("'") && v.endsWith("'")))
        {
            v = v.substring(1, v.length() - 1);
        }
        return v;
    }

    private String normalize(String value)
    {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT).replace("-", "_");
    }

    public String toDefaultParamsJson(AlgorithmManifest manifest)
    {
        JSONObject params = new JSONObject();
        params.put("modelPatterns", manifest.getModelPatterns());
        params.put("metricsPatterns", manifest.getMetricsPatterns());
        params.put("acceptedFormats", manifest.getAcceptedFormats());
        params.put("runtimeProfile", manifest.getRuntimeProfile());
        params.put("smokeImports", manifest.getSmokeImports());
        if (!StringUtils.isEmpty(manifest.getInferenceConfigJson()))
        {
            try
            {
                params.put("inference", JSONObject.parseObject(manifest.getInferenceConfigJson()));
            }
            catch (Exception ignored)
            {
                params.put("inferenceRaw", manifest.getInferenceConfigJson());
            }
        }
        return params.toJSONString();
    }
}
