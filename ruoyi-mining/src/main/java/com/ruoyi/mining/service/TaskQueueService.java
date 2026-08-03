package com.ruoyi.mining.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StreamOperations;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningTask;
import com.ruoyi.mining.mapper.MiningTaskMapper;

@Service
public class TaskQueueService
{
    private static final Logger log = LoggerFactory.getLogger(TaskQueueService.class);

    @Autowired
    private StreamOperations<String, Object, Object> streamOperations;

    @Autowired
    private IMiningTaskService miningTaskService;

    @Autowired
    private MiningTaskMapper miningTaskMapper;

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
        if (!MiningConstants.STATUS_PENDING.equals(task.getStatus())
                && !MiningConstants.STATUS_RETRYING.equals(task.getStatus()))
        {
            throw new RuntimeException("Task is not dispatchable, current: " + task.getStatus());
        }

        Map<String, Object> fields = new HashMap<>();
        fields.put("taskId", String.valueOf(taskId));
        fields.put("taskType", task.getTaskType());
        fields.put("bizType", task.getBizType() == null ? "" : task.getBizType());
        fields.put("bizId", task.getBizId() == null ? "" : String.valueOf(task.getBizId()));

        var recordId = streamOperations.add(MiningConstants.STREAM_KEY, fields);
        String streamId = recordId.getValue();

        int rows = miningTaskMapper.markTaskQueued(taskId, MiningConstants.STREAM_KEY, streamId);
        if (rows == 0)
        {
            log.info("Task dispatch skipped after stream write, id={}, streamId={}", taskId, streamId);
        }

        log.info("Task enqueued: id={}, streamId={}", taskId, streamId);
    }

    @Scheduled(fixedDelay = 10000)
    public void dispatchPendingTasks()
    {
        int exhausted = miningTaskMapper.markExhaustedRetryTasks();
        if (exhausted > 0)
        {
            log.warn("Marked exhausted retry tasks as FAILED, count={}", exhausted);
        }

        List<MiningTask> tasks = miningTaskMapper.selectDispatchableTasks(20);
        if (tasks == null || tasks.isEmpty())
        {
            return;
        }
        for (MiningTask task : tasks)
        {
            try
            {
                enqueueTask(task.getId());
            }
            catch (Exception e)
            {
                log.warn("Task {} dispatch skipped: {}", task.getId(), e.getMessage());
            }
        }
    }
}
