package com.ruoyi.mining.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.mining.domain.MiningModelTestRecord;
import com.ruoyi.mining.mapper.MiningModelTestRecordMapper;
import com.ruoyi.mining.service.IMiningModelTestRecordService;

@Service
public class MiningModelTestRecordServiceImpl implements IMiningModelTestRecordService
{
    @Autowired
    private MiningModelTestRecordMapper mapper;

    @Override
    public MiningModelTestRecord getById(Long id) { return mapper.selectById(id); }

    @Override
    public List<MiningModelTestRecord> listByModelId(Long modelId) { return mapper.selectByModelId(modelId); }

    @Override
    public List<MiningModelTestRecord> list(MiningModelTestRecord record) { return mapper.selectList(record); }

    @Override
    public int create(MiningModelTestRecord record) { return mapper.insert(record); }

    @Override
    public int update(MiningModelTestRecord record) { return mapper.update(record); }
}
