package com.ruoyi.mining.service.impl;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.domain.MiningModel;
import com.ruoyi.mining.service.IMiningModelApiConfigService;
import com.ruoyi.mining.service.IMiningModelCallLogService;
import com.ruoyi.mining.service.IMiningModelService;

@ExtendWith(MockitoExtension.class)
class ModelApiTestServiceTest
{
    @Mock
    private IMiningModelService modelService;

    @Mock
    private IMiningModelApiConfigService apiConfigService;

    @Mock
    private IMiningModelCallLogService callLogService;

    @InjectMocks
    private ModelApiTestService modelApiTestService;

    @Test
    void runningDeployStatusPassesServiceStateValidation()
    {
        MiningModel model = new MiningModel();
        model.setId(17L);
        model.setStatus("IMAGE_READY");
        model.setDeployStatus("RUNNING");
        when(modelService.selectMiningModelById(17L)).thenReturn(model);

        assertThrows(ServiceException.class,
                () -> modelApiTestService.testModel(17L, "{}", "admin"));

        verify(apiConfigService).getConfig(17L);
    }

    @Test
    void nonRunningDeployStatusFailsBeforeApiConfigLookup()
    {
        MiningModel model = new MiningModel();
        model.setId(17L);
        model.setStatus("RUNNING");
        model.setDeployStatus("IMAGE_READY");
        when(modelService.selectMiningModelById(17L)).thenReturn(model);

        assertThrows(ServiceException.class,
                () -> modelApiTestService.testModel(17L, "{}", "admin"));

        verifyNoInteractions(apiConfigService);
    }
}
