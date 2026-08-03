package com.ruoyi.mining.worker;

import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.connection.stream.Consumer;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.connection.stream.PendingMessages;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.data.redis.connection.stream.StreamOffset;
import org.springframework.data.redis.core.StreamOperations;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningTask;
import com.ruoyi.mining.service.IMiningDatasetService;
import com.ruoyi.mining.service.IMiningTaskLogService;
import com.ruoyi.mining.service.IMiningTaskService;
import com.ruoyi.mining.service.IMiningTrainingJobService;
import com.ruoyi.mining.service.impl.DeploymentService;
import com.ruoyi.mining.service.impl.MiningModelTestService;

@Service
public class TaskWorkerService
{
    private static final Logger log = LoggerFactory.getLogger(TaskWorkerService.class);
    private static final String CONSUMER_NAME = buildConsumerName();

    @Autowired
    private StreamOperations<String, Object, Object> streamOperations;

    @Autowired
    private IMiningTaskService miningTaskService;

    @Autowired
    private IMiningTaskLogService miningTaskLogService;

    @Autowired
    private IMiningDatasetService miningDatasetService;

    @Autowired
    private DeploymentService deploymentService;

    @Autowired
    private MiningModelTestService miningModelTestService;

    @Autowired
    private IMiningTrainingJobService miningTrainingJobService;

    @Scheduled(fixedDelay = 5000)
    public void poll()
    {
        try
        {
            processPending();
            processNew();
        }
        catch (Exception e)
        {
            log.error("Worker poll error: {}", e.getMessage(), e);
        }
    }

    private void processNew()
    {
        List<MapRecord<String, Object, Object>> records = streamOperations.read(
                Consumer.from(MiningConstants.STREAM_GROUP, CONSUMER_NAME),
                StreamOffset.create(MiningConstants.STREAM_KEY, ReadOffset.lastConsumed()));

        if (records == null || records.isEmpty()) return;

        for (MapRecord<String, Object, Object> record : records)
        {
            RecordId recordId = record.getId();
            Map<Object, Object> fields = record.getValue();
            String taskIdStr = (String) fields.get("taskId");
            try
            {
                Long taskId = Long.parseLong(taskIdStr);
                processTask(taskId);
                streamOperations.acknowledge(MiningConstants.STREAM_KEY, MiningConstants.STREAM_GROUP, recordId);
                streamOperations.delete(MiningConstants.STREAM_KEY, recordId);
            }
            catch (Exception e)
            {
                log.error("Failed to process record {}: {}", recordId, e.getMessage());
            }
        }
    }

    private void processPending()
    {
        try
        {
            PendingMessages pending = streamOperations.pending(
                    MiningConstants.STREAM_KEY, MiningConstants.STREAM_GROUP, Range.unbounded(), 10L);
            if (pending == null || pending.isEmpty()) return;
            for (var entry : pending)
            {
                RecordId recordId = entry.getId();
                List<MapRecord<String, Object, Object>> claimed = streamOperations.claim(
                        MiningConstants.STREAM_KEY, MiningConstants.STREAM_GROUP, CONSUMER_NAME,
                        Duration.ofMinutes(5), recordId);
                if (claimed != null)
                {
                    for (MapRecord<String, Object, Object> record : claimed)
                    {
                        Map<Object, Object> fields = record.getValue();
                        String taskIdStr = (String) fields.get("taskId");
                        if (taskIdStr != null)
                        {
                            Long taskId = Long.parseLong(taskIdStr);
                            processTask(taskId);
                            streamOperations.acknowledge(MiningConstants.STREAM_KEY,
                                    MiningConstants.STREAM_GROUP, record.getId());
                            streamOperations.delete(MiningConstants.STREAM_KEY, record.getId());
                        }
                    }
                }
            }
        }
        catch (Exception e)
        {
            log.debug("Pending skipped: {}", e.getMessage());
        }
    }

    private void processTask(Long taskId)
    {
        MiningTask task = miningTaskService.selectMiningTaskById(taskId);
        if (task == null) return;
        if (isTerminal(task.getStatus()))
        {
            miningTaskLogService.log(taskId, "INFO", "Worker skipped terminal task: " + task.getStatus());
            return;
        }
        if (!miningTaskService.markRunning(taskId, CONSUMER_NAME))
        {
            MiningTask latest = miningTaskService.selectMiningTaskById(taskId);
            miningTaskLogService.log(taskId, "INFO", "Worker skipped unclaimable task: "
                    + (latest == null ? "NOT_FOUND" : latest.getStatus()));
            return;
        }

        String taskType = task.getTaskType();
        Long bizId = task.getBizId();
        String bizType = task.getBizType();

        miningTaskLogService.log(taskId, "INFO", "Worker processing: " + taskType);

        try
        {
            if (MiningConstants.TASK_DATASET_PARSE.equals(taskType))
            {
                miningDatasetService.processDatasetParseTask(bizType, bizId, CONSUMER_NAME);
                miningTaskService.processSuccess(taskId, "{\"parsed\":true}");
            }
            else if (MiningConstants.TASK_IMAGE_VALIDATE.equals(taskType))
            {
                deploymentService.handleImageValidate(taskId, bizType, bizId);
            }
            else if (MiningConstants.TASK_MODEL_DEPLOY.equals(taskType))
            {
                deploymentService.handleDeploy(taskId, bizType, bizId);
            }
            else if (MiningConstants.TASK_MODEL_UNDEPLOY.equals(taskType))
            {
                deploymentService.handleUndeploy(taskId, bizType, bizId);
            }
            else if (MiningConstants.TASK_MODEL_REALTIME_INFER.equals(taskType))
            {
                miningModelTestService.processRealtimeInfer(taskId, bizId);
            }
            else if (MiningConstants.TASK_MODEL_BATCH_INFER.equals(taskType))
            {
                miningModelTestService.processBatchInfer(taskId, bizId);
            }
            else if (MiningConstants.TASK_MODEL_REDEPLOY.equals(taskType))
            {
                deploymentService.handleRedeploy(taskId, bizType, bizId);
            }
            else if (MiningConstants.TASK_TRAINING_JOB_RUN.equals(taskType))
            {
                miningTrainingJobService.runTrainingJob(taskId, bizId);
            }
            else
            {
                // Default simulated processing
                Thread.sleep(2000);
                boolean success = Math.random() > 0.3;
                if (success)
                {
                    miningTaskService.processSuccess(taskId, "{\"simulated\":true,\"result\":\"ok\"}");
                }
                else
                {
                    miningTaskService.processFailure(taskId, "Simulated failure for testing");
                }
            }
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            miningTaskService.processFailure(taskId, "Worker interrupted");
        }
        catch (Exception e)
        {
            miningTaskLogService.log(taskId, "ERROR", "Process failed: " + e.getMessage());
            miningTaskService.processFailure(taskId, e.getMessage());
        }
    }

    private boolean isTerminal(String status)
    {
        return MiningConstants.STATUS_SUCCESS.equals(status)
                || MiningConstants.STATUS_FAILED.equals(status)
                || MiningConstants.STATUS_CANCELLED.equals(status)
                || MiningConstants.STATUS_TIMEOUT.equals(status);
    }

    private static String buildConsumerName()
    {
        try
        {
            String host = InetAddress.getLocalHost().getHostName();
            String pid = ManagementFactory.getRuntimeMXBean().getName().split("@")[0];
            return MiningConstants.STREAM_CONSUMER_PREFIX + host + "-" + pid;
        }
        catch (Exception e)
        {
            return MiningConstants.STREAM_CONSUMER_PREFIX + java.util.UUID.randomUUID();
        }
    }
}
