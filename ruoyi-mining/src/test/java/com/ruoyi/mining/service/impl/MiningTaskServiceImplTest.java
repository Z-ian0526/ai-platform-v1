package com.ruoyi.mining.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningTask;
import com.ruoyi.mining.mapper.MiningTaskMapper;
import com.ruoyi.mining.service.IMiningTaskLogService;
import com.ruoyi.mining.service.TaskQueueService;

@ExtendWith(MockitoExtension.class)
class MiningTaskServiceImplTest
{
    private static final String TASK_TYPE = "MODEL_DEPLOY";

    @Mock
    private MiningTaskMapper miningTaskMapper;

    @Mock
    private IMiningTaskLogService miningTaskLogService;

    @Mock
    private TaskQueueService taskQueueService;

    @InjectMocks
    private MiningTaskServiceImpl miningTaskService;

    @Test
    void createTaskInitializesPendingTask()
    {
        when(miningTaskMapper.insertMiningTask(any(MiningTask.class)))
                .thenAnswer(invocation -> {
                    MiningTask inserted = invocation.getArgument(0);
                    inserted.setId(300L);
                    return 1;
                });

        MiningTask task = miningTaskService.createTask(TASK_TYPE, "MODEL", 88L, "operator");

        ArgumentCaptor<MiningTask> captor = ArgumentCaptor.forClass(MiningTask.class);
        verify(miningTaskMapper).insertMiningTask(captor.capture());
        MiningTask inserted = captor.getValue();

        assertEquals(300L, task.getId());
        assertEquals(TASK_TYPE, inserted.getTaskType());
        assertEquals("MODEL", inserted.getBizType());
        assertEquals(88L, inserted.getBizId());
        assertEquals(MiningConstants.STATUS_PENDING, inserted.getStatus());
        assertEquals(5, inserted.getPriority());
        assertEquals(0, inserted.getRetryCount());
        assertEquals(3, inserted.getMaxRetryCount());
        assertEquals("operator", inserted.getCreateBy());
        assertNotNull(inserted.getTaskNo());
        verify(miningTaskLogService).log(300L, "INFO",
                "Task created: type=MODEL_DEPLOY, bizType=MODEL");
    }

    @Test
    void enqueueTaskDelegatesToQueueService()
    {
        miningTaskService.enqueueTask(300L);

        verify(taskQueueService).enqueueTask(300L);
    }

    @Test
    void retryTaskResetsFailedTaskToPending()
    {
        MiningTask task = new MiningTask();
        task.setId(7L);
        task.setStatus("FAILED");
        task.setRetryCount(2);

        when(miningTaskMapper.selectMiningTaskById(7L)).thenReturn(task);
        when(miningTaskMapper.retryMiningTask(7L)).thenReturn(1);

        int rows = miningTaskService.retryTask(7L);

        assertEquals(1, rows);
        verify(miningTaskMapper).retryMiningTask(7L);
        verify(miningTaskMapper).selectMiningTaskById(7L);
    }
}
