package com.ruoyi.mining.service.impl;

import java.util.Map;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningModel;
import com.ruoyi.mining.domain.MiningModelApiConfig;
import com.ruoyi.mining.domain.MiningModelTestRecord;
import com.ruoyi.mining.domain.MiningTask;
import com.ruoyi.mining.service.IMiningModelApiConfigService;
import com.ruoyi.mining.service.IMiningModelService;
import com.ruoyi.mining.service.IMiningModelTestRecordService;
import com.ruoyi.mining.service.IMiningTaskLogService;
import com.ruoyi.mining.service.IMiningTaskService;

@Service
public class MiningModelTestService
{
    private static final Logger log = LoggerFactory.getLogger(MiningModelTestService.class);
    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private IMiningModelService miningModelService;

    @Autowired
    private IMiningModelApiConfigService apiConfigService;

    @Autowired
    private IMiningModelTestRecordService testRecordService;

    @Autowired
    private IMiningTaskService miningTaskService;

    @Autowired
    private IMiningTaskLogService miningTaskLogService;

    /**
     * Real-time inference.
     * Creates a MODEL_REALTIME_INFER task for asynchronous processing.
     */
    public MiningModelTestRecord realtimeInfer(Long modelId, Long datasetId,
            String inputJson, String paramsJson, String testedBy)
    {
        MiningModel model = miningModelService.selectMiningModelById(modelId);
        if (model == null)
        {
            throw new ServiceException("Model not found: " + modelId);
        }

        MiningModelTestRecord record = new MiningModelTestRecord();
        record.setModelId(modelId);
        record.setVersionId(model.getCurrentVersionId());
        record.setDatasetId(datasetId);
        record.setInputJson(inputJson);
        record.setParamsJson(paramsJson);
        record.setStatus(MiningConstants.STATUS_PENDING);
        record.setTestedBy(testedBy);
        testRecordService.create(record);

        MiningTask task = miningTaskService.createTask(MiningConstants.TASK_MODEL_REALTIME_INFER,
                "MODEL_TEST_RECORD", record.getId(), testedBy);
        miningTaskService.enqueueTask(task.getId());

        log.info("Realtime inference task created: record={}, task={}, model={}",
                record.getId(), task.getId(), modelId);
        return record;
    }

    /**
     * Batch inference.
     * Creates a MODEL_BATCH_INFER task for asynchronous processing.
     */
    public MiningModelTestRecord batchInfer(Long modelId, Long datasetId,
            String paramsJson, String testedBy)
    {
        MiningModel model = miningModelService.selectMiningModelById(modelId);
        if (model == null)
        {
            throw new ServiceException("Model not found: " + modelId);
        }

        MiningModelTestRecord record = new MiningModelTestRecord();
        record.setModelId(modelId);
        record.setVersionId(model.getCurrentVersionId());
        record.setDatasetId(datasetId);
        record.setParamsJson(paramsJson);
        record.setStatus(MiningConstants.STATUS_PENDING);
        record.setTestedBy(testedBy);
        testRecordService.create(record);

        MiningTask task = miningTaskService.createTask(MiningConstants.TASK_MODEL_BATCH_INFER,
                "MODEL", record.getId(), testedBy);
        miningTaskService.enqueueTask(task.getId());

        log.info("Batch inference task created: record={}, task={}, model={}",
                record.getId(), task.getId(), modelId);
        return record;
    }

    /**
     * Process realtime inference (called by TaskWorkerService).
     */
    public void processRealtimeInfer(Long taskId, Long recordId)
    {
        miningTaskLogService.log(taskId, "INFO", "MODEL_REALTIME_INFER started for record " + recordId);

        MiningModelTestRecord record = testRecordService.getById(recordId);
        if (record == null)
        {
            miningTaskService.processFailure(taskId, "Test record not found: " + recordId);
            return;
        }

        long start = System.currentTimeMillis();
        updateRecordStatus(recordId, MiningConstants.STATUS_RUNNING, null, null, null);

        try
        {
            MiningModel model = miningModelService.syncRuntimeStatus(record.getModelId(), false, record.getTestedBy());
            if (model == null || !MiningConstants.MODEL_STATUS_RUNNING.equals(model.getDeployStatus()))
            {
                finishRealtimeFailure(taskId, recordId, start, "Model service is not running.");
                return;
            }

            MiningModelApiConfig apiConfig = apiConfigService.getConfig(record.getModelId());
            if (apiConfig == null || apiConfig.getApiUrl() == null || apiConfig.getApiUrl().isEmpty()
                    || !"ENABLED".equals(apiConfig.getStatus()))
            {
                finishRealtimeFailure(taskId, recordId, start, "Model API config is disabled or missing.");
                return;
            }

            HttpHeaders headers = buildHeaders(apiConfig.getRequestTemplate());
            HttpMethod method = "GET".equalsIgnoreCase(apiConfig.getMethod()) ? HttpMethod.GET : HttpMethod.POST;
            HttpEntity<String> entity = new HttpEntity<>(
                    HttpMethod.GET.equals(method) ? null : (record.getInputJson() == null ? "{}" : record.getInputJson()),
                    headers);

            ResponseEntity<String> response = restTemplate.exchange(apiConfig.getApiUrl(), method, entity, String.class);
            long duration = System.currentTimeMillis() - start;
            String resultJson = normalizeResultJson(response.getBody());

            updateRecordStatus(recordId, MiningConstants.STATUS_SUCCESS, resultJson, duration, null);
            miningTaskLogService.log(taskId, "INFO", "MODEL_REALTIME_INFER done: status=SUCCESS");
            miningTaskService.processSuccess(taskId,
                    "{\"recordId\":" + recordId + ",\"status\":\"SUCCESS\"}");
        }
        catch (RestClientResponseException e)
        {
            String errMsg = trimError(e.getMessage());
            String responseBody = e.getResponseBodyAsString();
            String resultJson = responseBody == null || responseBody.isEmpty()
                    ? JSON.toJSONString(Map.of("error", errMsg))
                    : normalizeResultJson(responseBody);
            finishRealtimeFailure(taskId, recordId, start, errMsg, resultJson);
        }
        catch (Exception e)
        {
            String errMsg = trimError(e.getMessage());
            finishRealtimeFailure(taskId, recordId, start, errMsg);
        }
    }

    /**
     * Process batch inference (called by TaskWorkerService).
     */
    public void processBatchInfer(Long taskId, Long recordId)
    {
        miningTaskLogService.log(taskId, "INFO", "MODEL_BATCH_INFER started for record " + recordId);

        MiningModelTestRecord record = testRecordService.getById(recordId);
        if (record == null)
        {
            miningTaskService.processFailure(taskId, "Test record not found: " + recordId);
            return;
        }

        try
        {
            long start = System.currentTimeMillis();
            Thread.sleep(3000); // Simulate batch processing time

            boolean success = Math.random() > 0.15;

            String result;
            if (success)
            {
                int batchSize = 5 + (int)(Math.random() * 10);
                result = "{\"batch_size\":" + batchSize + ",\"success\":" + (batchSize - 1)
                        + ",\"failed\":1,\"predictions\":[{\"id\":1,\"prediction\":\"positive\",\"confidence\":0.95}]}";
            }
            else
            {
                result = "{\"error\":\"Batch inference failed: dataset not parseable\"}";
            }

            long duration = System.currentTimeMillis() - start;

            MiningModelTestRecord update = new MiningModelTestRecord();
            update.setId(recordId);
            update.setResultJson(result);
            update.setStatus(success ? "SUCCESS" : "FAILED");
            update.setDurationMs(duration);
            if (!success) update.setFailReason("Simulated batch failure");
            testRecordService.update(update);

            miningTaskLogService.log(taskId, "INFO",
                    "MODEL_BATCH_INFER done: status=" + (success ? "SUCCESS" : "FAILED"));

            miningTaskService.processSuccess(taskId,
                    "{\"recordId\":" + recordId + ",\"status\":\""
                            + (success ? "SUCCESS" : "FAILED") + "\"}");
        }
        catch (Exception e)
        {
            miningTaskService.processFailure(taskId, "BATCH_INFER error: " + e.getMessage());
        }
    }

    private void finishRealtimeFailure(Long taskId, Long recordId, long start, String reason)
    {
        finishRealtimeFailure(taskId, recordId, start, reason, JSON.toJSONString(Map.of("error", reason)));
    }

    private void finishRealtimeFailure(Long taskId, Long recordId, long start, String reason, String resultJson)
    {
        long duration = System.currentTimeMillis() - start;
        updateRecordStatus(recordId, MiningConstants.STATUS_FAILED, resultJson, duration, reason);
        miningTaskLogService.log(taskId, "WARN", "MODEL_REALTIME_INFER done: status=FAILED - " + reason);
        miningTaskService.processSuccess(taskId,
                "{\"recordId\":" + recordId + ",\"status\":\"FAILED\"}");
    }

    private void updateRecordStatus(Long recordId, String status, String resultJson, Long durationMs, String failReason)
    {
        MiningModelTestRecord update = new MiningModelTestRecord();
        update.setId(recordId);
        update.setStatus(status);
        update.setResultJson(resultJson);
        update.setDurationMs(durationMs);
        update.setFailReason(failReason);
        testRecordService.update(update);
    }

    private String normalizeResultJson(String value)
    {
        if (value == null || value.isEmpty())
        {
            return "{}";
        }
        try
        {
            JSON.parse(value);
            return value;
        }
        catch (Exception e)
        {
            return JSON.toJSONString(Map.of("response", value));
        }
    }

    private String trimError(String errMsg)
    {
        if (errMsg != null && errMsg.length() > 800)
        {
            return errMsg.substring(0, 800);
        }
        return errMsg == null ? "Unknown error" : errMsg;
    }

    private HttpHeaders buildHeaders(String headerJson)
    {
        HttpHeaders headers = new HttpHeaders();
        if (headerJson != null && !headerJson.trim().isEmpty())
        {
            JSONObject parsed = JSON.parseObject(headerJson);
            for (Map.Entry<String, Object> entry : parsed.entrySet())
            {
                if (entry.getKey() != null && entry.getValue() != null)
                {
                    headers.set(entry.getKey(), String.valueOf(entry.getValue()));
                }
            }
        }
        if (headers.getFirst(HttpHeaders.CONTENT_TYPE) == null)
        {
            headers.setContentType(MediaType.APPLICATION_JSON);
        }
        return headers;
    }
}
