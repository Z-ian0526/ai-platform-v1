package com.ruoyi.mining.service.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningTask;
import com.ruoyi.mining.mapper.MiningTaskMapper;
import com.ruoyi.mining.service.IMiningTaskLogService;
import com.ruoyi.mining.service.IMiningTaskService;
import com.ruoyi.mining.service.TaskQueueService;

@Service
public class MiningTaskServiceImpl implements IMiningTaskService
{
    private static final Logger log = LoggerFactory.getLogger(MiningTaskServiceImpl.class);
    private static final DateTimeFormatter TASK_NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Autowired
    private MiningTaskMapper miningTaskMapper;

    @Autowired
    @org.springframework.context.annotation.Lazy
    private TaskQueueService taskQueueService;

    @Autowired
    private IMiningTaskLogService miningTaskLogService;

    @Override
    public MiningTask selectMiningTaskById(Long id)
    {
        return miningTaskMapper.selectMiningTaskById(id);
    }

    @Override
    public List<MiningTask> selectMiningTaskList(MiningTask miningTask)
    {
        return miningTaskMapper.selectMiningTaskList(miningTask);
    }

    @Override
    public int insertMiningTask(MiningTask miningTask)
    {
        return miningTaskMapper.insertMiningTask(miningTask);
    }

    @Override
    public int updateMiningTask(MiningTask miningTask)
    {
        return miningTaskMapper.updateMiningTask(miningTask);
    }

    @Override
    public MiningTask createTask(String taskType, String bizType, Long bizId, String createBy)
    {
        MiningTask task = new MiningTask();
        task.setTaskNo(generateTaskNo());
        task.setTaskType(taskType);
        task.setBizType(bizType);
        task.setBizId(bizId);
        task.setStatus(MiningConstants.STATUS_PENDING);
        task.setPriority(5);
        task.setRetryCount(0);
        task.setMaxRetryCount(3);
        task.setCreateBy(createBy);
        miningTaskMapper.insertMiningTask(task);

        miningTaskLogService.log(task.getId(), "INFO",
                "Task created: type=" + taskType + ", bizType=" + bizType);

        return task;
    }

    @Override
    public int retryTask(Long id)
    {
        MiningTask task = miningTaskMapper.selectMiningTaskById(id);
        if (task == null)
        {
            throw new ServiceException("Task does not exist");
        }
        if (!MiningConstants.STATUS_FAILED.equals(task.getStatus())
                && !MiningConstants.STATUS_TIMEOUT.equals(task.getStatus()))
        {
            throw new ServiceException("Only failed or timeout tasks can be retried");
        }
        Integer retryCount = task.getRetryCount() == null ? 0 : task.getRetryCount();
        Integer maxRetryCount = task.getMaxRetryCount();
        if (maxRetryCount != null && retryCount >= maxRetryCount)
        {
            throw new ServiceException("Task retry limit exceeded");
        }

        int result = miningTaskMapper.retryMiningTask(id);
        miningTaskLogService.log(id, "INFO", "Task retry triggered, new retry count: " + (retryCount + 1));

        return result;
    }

    @Override
    public void enqueueTask(Long id)
    {
        taskQueueService.enqueueTask(id);
    }

    @Override
    public void processSuccess(Long id, String result)
    {
        MiningTask update = new MiningTask();
        update.setId(id);
        update.setStatus(MiningConstants.STATUS_SUCCESS);
        update.setResult(result);
        update.setFinishedTime(new Date());
        miningTaskMapper.updateMiningTask(update);

        miningTaskLogService.log(id, "INFO", "Task succeeded: " + result);
        log.info("Task {} -> SUCCESS", id);
    }

    @Override
    public void processFailure(Long id, String reason)
    {
        MiningTask task = miningTaskMapper.selectMiningTaskById(id);
        if (task == null)
        {
            log.warn("processFailure called for non-existent task: {}", id);
            return;
        }

        int retryCount = task.getRetryCount() == null ? 0 : task.getRetryCount();
        int maxRetry = task.getMaxRetryCount() == null ? 3 : task.getMaxRetryCount();

        MiningTask update = new MiningTask();
        update.setId(id);
        update.setFailReason(reason);
        update.setFinishedTime(new Date());

        if (retryCount < maxRetry)
        {
            update.setStatus(MiningConstants.STATUS_PENDING);
            update.setRetryCount(retryCount + 1);
            miningTaskMapper.updateMiningTask(update);
            miningTaskLogService.log(id, "WARN",
                    "Task failed, auto-retry: " + (retryCount + 1) + "/" + maxRetry + " - " + reason);
            try
            {
                taskQueueService.enqueueTask(id);
            }
            catch (Exception e)
            {
                log.warn("Task {} auto-retry enqueue failed: {}", id, e.getMessage());
            }
        }
        else
        {
            update.setStatus(MiningConstants.STATUS_FAILED);
            miningTaskMapper.updateMiningTask(update);
            miningTaskLogService.log(id, "ERROR",
                    "Task exhausted retries (" + maxRetry + "): " + reason);
        }
    }

    private String generateTaskNo()
    {
        return "MT" + LocalDateTime.now().format(TASK_NO_FORMATTER)
                + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }
}
