package com.ruoyi.mining.service.impl;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningModel;
import com.ruoyi.mining.domain.MiningModelTestRecord;
import com.ruoyi.mining.service.IMiningModelService;
import com.ruoyi.mining.service.IMiningModelTestRecordService;
import com.ruoyi.mining.service.IMiningTaskLogService;
import com.ruoyi.mining.service.IMiningTaskService;

@Service
public class MiningModelTestService
{
    private static final Logger log = LoggerFactory.getLogger(MiningModelTestService.class);

    @Autowired
    private IMiningModelService miningModelService;

    @Autowired
    private IMiningModelTestRecordService testRecordService;

    @Autowired
    private IMiningTaskService miningTaskService;

    @Autowired
    private IMiningTaskLogService miningTaskLogService;

    /**
     * Real-time inference.
     * Simulates calling model API and returns result immediately.
     */
    public MiningModelTestRecord realtimeInfer(Long modelId, Long datasetId,
            String inputJson, String paramsJson, String testedBy)
    {
        MiningModel model = miningModelService.selectMiningModelById(modelId);
        if (model == null)
        {
            throw new ServiceException("Model not found: " + modelId);
        }

        long start = System.currentTimeMillis();

        MiningModelTestRecord record = new MiningModelTestRecord();
        record.setModelId(modelId);
        record.setVersionId(model.getCurrentVersionId());
        record.setDatasetId(datasetId);
        record.setInputJson(inputJson);
        record.setParamsJson(paramsJson);
        record.setStatus("RUNNING");
        record.setTestedBy(testedBy);
        testRecordService.create(record);

        try
        {
            Thread.sleep(500);
            boolean success = Math.random() > 0.1;

            String result;
            if (success)
            {
                result = "{\"prediction\":\"positive\",\"confidence\":0.92,\"inference_time_ms\":"
                        + (System.currentTimeMillis() - start) + "}";
            }
            else
            {
                result = "{\"error\":\"Inference timeout or model not responding\"}";
            }

            long duration = System.currentTimeMillis() - start;

            MiningModelTestRecord update = new MiningModelTestRecord();
            update.setId(record.getId());
            update.setResultJson(result);
            update.setStatus(success ? "SUCCESS" : "FAILED");
            update.setDurationMs(duration);
            if (!success) update.setFailReason("Simulated inference error");
            testRecordService.update(update);

            record.setResultJson(result);
            record.setStatus(update.getStatus());
            record.setDurationMs(duration);

            log.info("Realtime inference {}: model={}, duration={}ms, status={}",
                    record.getId(), modelId, duration, record.getStatus());
        }
        catch (Exception e)
        {
            long duration = System.currentTimeMillis() - start;
            MiningModelTestRecord update = new MiningModelTestRecord();
            update.setId(record.getId());
            update.setStatus("ERROR");
            update.setDurationMs(duration);
            update.setFailReason(e.getMessage());
            testRecordService.update(update);
            throw new RuntimeException("Realtime inference failed: " + e.getMessage(), e);
        }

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

        miningTaskService.createTask(MiningConstants.TASK_MODEL_BATCH_INFER,
                "MODEL", record.getId(), testedBy);

        log.info("Batch inference task created: record={}, model={}", record.getId(), modelId);
        return record;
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
}
