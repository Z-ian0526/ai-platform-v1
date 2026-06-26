package com.ruoyi.mining.service;

import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.mining.domain.MiningFileRecord;

public interface IMiningFileRecordService
{
    public MiningFileRecord selectMiningFileRecordById(Long id);

    public List<MiningFileRecord> selectMiningFileRecordList(MiningFileRecord miningFileRecord);

    public int insertMiningFileRecord(MiningFileRecord miningFileRecord);

    public int updateMiningFileRecord(MiningFileRecord miningFileRecord);

    public MiningFileRecord uploadFile(MultipartFile file, String bizType, Long bizId, String createBy);

    public Resource downloadFile(Long id);

    public String presignedUrl(Long id);

    public int deleteMiningFileRecordById(Long id);
}
