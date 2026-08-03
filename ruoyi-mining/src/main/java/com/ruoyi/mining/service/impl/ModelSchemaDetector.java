package com.ruoyi.mining.service.impl;

import java.net.URI;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.mining.domain.MiningModelIoTemplate;
import com.ruoyi.mining.service.IMiningModelIoTemplateService;

@Service
public class ModelSchemaDetector
{
    private static final Logger log = LoggerFactory.getLogger(ModelSchemaDetector.class);
    private static final int MAX_REF_DEPTH = 20;

    @Autowired
    private IMiningModelIoTemplateService ioTemplateService;

    private final RestTemplate restTemplate;

    public ModelSchemaDetector()
    {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        restTemplate = new RestTemplate(factory);
    }

    public void detectIfMissing(Long modelId, Long versionId, String serviceUrl, String apiUrl)
    {
        detectIfMissing(modelId, versionId, serviceUrl, apiUrl, 1, 0);
    }

    public DetectionResult detectIfMissing(Long modelId, Long versionId, String serviceUrl,
            String apiUrl, int maxAttempts, long retryIntervalMs)
    {
        MiningModelIoTemplate existing = ioTemplateService.getTemplate(modelId);
        boolean inputMissing = !hasSchema(existing == null ? null : existing.getInputSchema());
        boolean outputMissing = !hasSchema(existing == null ? null : existing.getOutputSchema());
        if (!inputMissing && !outputMissing)
        {
            return DetectionResult.skipped("IO template already has schema");
        }

        if (serviceUrl == null || serviceUrl.trim().isEmpty())
        {
            return DetectionResult.failed("Model service URL is empty");
        }

        int attempts = Math.max(maxAttempts, 1);
        String lastReason = "No schema endpoint or OpenAPI schema found";
        for (int attempt = 1; attempt <= attempts; attempt++)
        {
            try
            {
                DetectedSchema detected = detectFromSchemaEndpoint(serviceUrl);
                if (detected == null)
                {
                    detected = detectFromOpenApi(serviceUrl, predictPath(serviceUrl, apiUrl));
                }
                if (detected == null || (!hasSchema(detected.inputSchema) && !hasSchema(detected.outputSchema)))
                {
                    log.info("No model schema detected for model {}, attempt {}/{}", modelId, attempt, attempts);
                    waitBeforeRetry(attempt, attempts, retryIntervalMs);
                    continue;
                }

                MiningModelIoTemplate template = new MiningModelIoTemplate();
                template.setModelId(modelId);
                template.setVersionId(versionId);
                template.setInputSchema(inputMissing
                        ? schemaWithMeta(defaultSchema(detected.inputSchema), detected.taskType, "detected")
                        : existing.getInputSchema());
                template.setOutputSchema(outputMissing
                        ? schemaWithMeta(defaultSchema(detected.outputSchema), detected.taskType, "detected")
                        : existing.getOutputSchema());
                template.setExampleRequest("{}");
                template.setExampleResponse("{}");
                ioTemplateService.saveOrUpdate(template);
                log.info("Model schema detected and saved for model {}", modelId);
                return DetectionResult.success("Model schema detected and saved");
            }
            catch (Exception e)
            {
                lastReason = e.getMessage();
                log.warn("Model schema detection skipped for model {}, attempt {}/{}: {}",
                        modelId, attempt, attempts, e.getMessage());
                waitBeforeRetry(attempt, attempts, retryIntervalMs);
            }
        }
        return DetectionResult.failed(lastReason);
    }

    private void waitBeforeRetry(int attempt, int attempts, long retryIntervalMs)
    {
        if (attempt >= attempts || retryIntervalMs <= 0)
        {
            return;
        }
        try
        {
            Thread.sleep(retryIntervalMs);
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
        }
    }

    private DetectedSchema detectFromSchemaEndpoint(String serviceUrl)
    {
        try
        {
            JSONObject response = restTemplate.getForObject(
                    URI.create(trimSlash(serviceUrl) + "/schema"), JSONObject.class);
            if (response == null)
            {
                return null;
            }
            String input = schemaText(response.get("inputSchema"));
            String output = schemaText(response.get("outputSchema"));
            String taskType = response.getString("taskType");
            return hasSchema(input) || hasSchema(output) ? new DetectedSchema(input, output, taskType) : null;
        }
        catch (Exception e)
        {
            return null;
        }
    }

    private DetectedSchema detectFromOpenApi(String serviceUrl, String predictPath)
    {
        try
        {
            JSONObject document = restTemplate.getForObject(
                    URI.create(trimSlash(serviceUrl) + "/openapi.json"), JSONObject.class);
            JSONObject paths = document == null ? null : document.getJSONObject("paths");
            JSONObject path = paths == null ? null : paths.getJSONObject(predictPath);
            JSONObject operation = path == null ? null : path.getJSONObject("post");
            if (operation == null)
            {
                return null;
            }

            JSONObject requestBody = operation.getJSONObject("requestBody");
            JSONObject input = contentSchema(requestBody == null ? null : requestBody.getJSONObject("content"));
            JSONObject output = responseSchema(operation.getJSONObject("responses"));
            return new DetectedSchema(
                    schemaText(resolveRefs(input, document, new HashSet<>(), 0)),
                    schemaText(resolveRefs(output, document, new HashSet<>(), 0)),
                    null);
        }
        catch (StackOverflowError e)
        {
            log.warn("OpenAPI schema detection skipped: recursive schema refs exceeded JVM stack");
            return null;
        }
        catch (Exception e)
        {
            return null;
        }
    }

    private JSONObject responseSchema(JSONObject responses)
    {
        if (responses != null)
        {
            for (Map.Entry<String, Object> entry : responses.entrySet())
            {
                if (entry.getKey().startsWith("2") && entry.getValue() instanceof JSONObject)
                {
                    return contentSchema(((JSONObject) entry.getValue()).getJSONObject("content"));
                }
            }
        }
        return null;
    }

    private JSONObject contentSchema(JSONObject content)
    {
        if (content == null)
        {
            return null;
        }
        JSONObject media = content.getJSONObject("application/json");
        if (media == null)
        {
            for (Map.Entry<String, Object> entry : content.entrySet())
            {
                if (entry.getKey().endsWith("+json") && entry.getValue() instanceof JSONObject)
                {
                    media = (JSONObject) entry.getValue();
                    break;
                }
            }
        }
        return media == null ? null : media.getJSONObject("schema");
    }

    private JSONObject resolveRefs(JSONObject schema, JSONObject document, Set<String> resolving, int depth)
    {
        if (schema == null)
        {
            return null;
        }
        if (depth > MAX_REF_DEPTH)
        {
            JSONObject truncated = new JSONObject();
            truncated.put("type", "object");
            truncated.put("x-ref-truncated", true);
            return truncated;
        }
        String ref = schema.getString("$ref");
        if (ref != null && ref.startsWith("#/"))
        {
            if (!resolving.add(ref))
            {
                JSONObject circular = new JSONObject();
                circular.put("$ref", ref);
                circular.put("x-ref-circular", true);
                return circular;
            }
            Object target = document;
            for (String part : ref.substring(2).split("/"))
            {
                target = target instanceof JSONObject ? ((JSONObject) target).get(part) : null;
            }
            JSONObject resolved = target instanceof JSONObject
                    ? JSON.parseObject(JSON.toJSONString(target)) : schema;
            try
            {
                return resolveRefs(resolved, document, resolving, depth + 1);
            }
            finally
            {
                resolving.remove(ref);
            }
        }

        JSONObject copy = JSON.parseObject(JSON.toJSONString(schema));
        for (Map.Entry<String, Object> entry : new java.util.ArrayList<>(copy.entrySet()))
        {
            Object value = entry.getValue();
            if (value instanceof JSONObject)
            {
                copy.put(entry.getKey(), resolveRefs((JSONObject) value, document, resolving, depth + 1));
            }
            else if (value instanceof JSONArray)
            {
                JSONArray array = (JSONArray) value;
                for (int i = 0; i < array.size(); i++)
                {
                    if (array.get(i) instanceof JSONObject)
                    {
                        array.set(i, resolveRefs(array.getJSONObject(i), document, resolving, depth + 1));
                    }
                }
            }
        }
        return copy;
    }

    private String predictPath(String serviceUrl, String apiUrl)
    {
        if (apiUrl == null || serviceUrl == null || !apiUrl.startsWith(serviceUrl))
        {
            return "/predict";
        }
        String path = apiUrl.substring(serviceUrl.length());
        return path.isEmpty() ? "/predict" : path;
    }

    private String schemaText(Object schema)
    {
        if (schema == null)
        {
            return null;
        }
        return schema instanceof String ? (String) schema : JSON.toJSONString(schema);
    }

    private boolean hasSchema(String schema)
    {
        return schema != null && !schema.trim().isEmpty() && !"{}".equals(schema.trim());
    }

    private String defaultSchema(String schema)
    {
        return hasSchema(schema) ? schema : "{}";
    }

    private String schemaWithMeta(String schema, String taskType, String source)
    {
        if (!hasSchema(schema))
        {
            return "{}";
        }
        try
        {
            JSONObject object = JSON.parseObject(schema);
            if (object == null || object.isEmpty())
            {
                return schema;
            }
            if (source != null && !source.trim().isEmpty())
            {
                object.putIfAbsent("x-template-source", source);
            }
            if (taskType != null && !taskType.trim().isEmpty())
            {
                object.putIfAbsent("x-task-type", taskType.trim());
            }
            return JSON.toJSONString(object);
        }
        catch (Exception e)
        {
            return schema;
        }
    }

    private String trimSlash(String value)
    {
        return value == null ? "" : value.replaceAll("/+$", "");
    }

    private static class DetectedSchema
    {
        private final String inputSchema;
        private final String outputSchema;
        private final String taskType;

        private DetectedSchema(String inputSchema, String outputSchema, String taskType)
        {
            this.inputSchema = inputSchema;
            this.outputSchema = outputSchema;
            this.taskType = taskType;
        }
    }

    public static class DetectionResult
    {
        private final boolean success;
        private final boolean skipped;
        private final String message;

        private DetectionResult(boolean success, boolean skipped, String message)
        {
            this.success = success;
            this.skipped = skipped;
            this.message = message;
        }

        public static DetectionResult success(String message)
        {
            return new DetectionResult(true, false, message);
        }

        public static DetectionResult skipped(String message)
        {
            return new DetectionResult(false, true, message);
        }

        public static DetectionResult failed(String message)
        {
            return new DetectionResult(false, false, message);
        }

        public boolean isSuccess() { return success; }
        public boolean isSkipped() { return skipped; }
        public String getMessage() { return message; }
    }
}
