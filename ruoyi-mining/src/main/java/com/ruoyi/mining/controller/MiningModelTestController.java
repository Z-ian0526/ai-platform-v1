package com.ruoyi.mining.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.mining.domain.MiningModelTestRecord;
import com.ruoyi.mining.service.IMiningModelTestRecordService;
import com.ruoyi.mining.service.impl.MiningModelTestService;

@RestController
@RequestMapping("/mining/model-test")
public class MiningModelTestController extends BaseController
{
    @Autowired
    private MiningModelTestService miningModelTestService;

    @Autowired
    private IMiningModelTestRecordService testRecordService;

    /** Real-time inference */
    @PreAuthorize("@ss.hasPermi('mining:modelTest:realtime')")
    @Log(title = "Model realtime infer", businessType = BusinessType.OTHER)
    @PostMapping("/realtime")
    public AjaxResult realtime(@RequestBody MiningModelTestRecord record)
    {
        record.setTestedBy(getUsername());
        return success(miningModelTestService.realtimeInfer(
                record.getModelId(), record.getDatasetId(),
                record.getInputJson(), record.getParamsJson(),
                record.getTestedBy()));
    }

    /** Batch inference */
    @PreAuthorize("@ss.hasPermi('mining:modelTest:batch')")
    @Log(title = "Model batch infer", businessType = BusinessType.OTHER)
    @PostMapping("/batch")
    public AjaxResult batch(@RequestBody MiningModelTestRecord record)
    {
        record.setTestedBy(getUsername());
        return success(miningModelTestService.batchInfer(
                record.getModelId(), record.getDatasetId(),
                record.getParamsJson(), record.getTestedBy()));
    }

    /** Query test records */
    @PreAuthorize("@ss.hasPermi('mining:modelTest:query')")
    @GetMapping("/records")
    public TableDataInfo records(MiningModelTestRecord record)
    {
        startPage();
        List<MiningModelTestRecord> list = testRecordService.list(record);
        return getDataTable(list);
    }

    /** Get single test record */
    @PreAuthorize("@ss.hasPermi('mining:modelTest:query')")
    @GetMapping("/records/{id}")
    public AjaxResult getRecord(@PathVariable Long id)
    {
        return success(testRecordService.getById(id));
    }
}
