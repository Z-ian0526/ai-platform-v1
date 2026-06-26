package com.ruoyi.mining.service;

import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StreamOperations;
import org.springframework.stereotype.Service;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningTask;

@Service
public class TaskQueueService
{
    private static final Logger log = LoggerFactory.getLogger(TaskQueueService.class);

    @Autowired
    private StreamOperations<String, Object, Object> streamOperations;

    @Autowired
    private IMiningTaskService miningTaskService;

    /**
     * Enqueue a task to Redis Stream.
     * Updates task status to QUEUED and sets stream_id.
     */
    public void enqueueTask(Long taskId)
    {
        MiningTask task = miningTaskService.selectMiningTaskById(taskId);
        if (task == null)
        {
            throw new RuntimeException("Task not found: " + taskId);
        }
        if (!MiningConstants.STATUS_PENDING.equals(task.getStatus()))
        {
            throw new RuntimeException("Task is not in PENDING status, current: " + task.getStatus());
        }

        Map<String, Object> fields = new HashMap<>();
        fields.put("taskId", String.valueOf(taskId));
        fields.put("taskType", task.getTaskType());
        fields.put("bizType", task.getBizType() == null ? "" : task.getBizType());
        fields.put("bizId", task.getBizId() == null ? "" : String.valueOf(task.getBizId()));

        var recordId = streamOperations.add(MiningConstants.STREAM_KEY, fields);
        String streamId = recordId.getValue();

        // Update task status
        MiningTask update = new MiningTask();
        update.setId(taskId);
        update.setStatus(MiningConstants.STATUS_QUEUED);
        update.setStreamId(streamId);
        miningTaskService.updateMiningTask(update);

        log.info("Task enqueued: id={}, streamId={}", taskId, streamId);
    }
}
