package com.ruoyi.mining.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ruoyi.mining.domain.MiningTask;
import com.ruoyi.mining.mapper.MiningTaskMapper;
import com.ruoyi.mining.service.IMiningTaskLogService;
import com.ruoyi.mining.service.TaskQueueService;

@ExtendWith(MockitoExtension.class)
class MiningTaskServiceImplTest
{
    @Mock
    private MiningTaskMapper miningTaskMapper;

    @Mock
    private IMiningTaskLogService miningTaskLogService;

    @Mock
    private TaskQueueService taskQueueService;

    @InjectMocks
    private MiningTaskServiceImpl miningTaskService;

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
