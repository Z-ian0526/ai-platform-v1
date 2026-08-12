package com.ruoyi.mining.service.impl;

import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningFileRecord;
import com.ruoyi.mining.domain.MiningTrainingAlgorithm;
import com.ruoyi.mining.domain.ResourceCategoryStandard;
import com.ruoyi.mining.mapper.MiningTrainingAlgorithmMapper;
import com.ruoyi.mining.mapper.ResourceCategoryStandardMapper;
import com.ruoyi.mining.service.IMiningFileRecordService;
import com.ruoyi.mining.service.IMiningTrainingAlgorithmService;
import com.ruoyi.mining.training.manifest.AlgorithmManifest;
import com.ruoyi.mining.training.manifest.AlgorithmPackageValidator;
import com.ruoyi.mining.training.manifest.AlgorithmManifestParser;
import com.ruoyi.mining.training.TrainingAlgorithmImageBuilder;

@Service
public class MiningTrainingAlgorithmServiceImpl implements IMiningTrainingAlgorithmService
{
    private static final String DEFAULT_ENTRYPOINT = "python train.py";

    private static final String TYPE_SPECIALTY = "SPECIALTY";

    private static final String TYPE_SCENE = "SCENE";

    private static final String TYPE_CATEGORY = "CATEGORY";

    @Autowired
    private MiningTrainingAlgorithmMapper algorithmMapper;

    @Autowired
    private ResourceCategoryStandardMapper categoryStandardMapper;

    @Autowired
    private IMiningFileRecordService fileRecordService;

    @Autowired
    private AlgorithmManifestParser manifestParser;

    @Autowired
    private AlgorithmPackageValidator packageValidator;

    @Autowired
    private TrainingAlgorithmImageBuilder imageBuilder;

    @Override
    public MiningTrainingAlgorithm selectMiningTrainingAlgorithmById(Long id)
    {
        return algorithmMapper.selectMiningTrainingAlgorithmById(id);
    }

    @Override
    public List<MiningTrainingAlgorithm> selectMiningTrainingAlgorithmList(MiningTrainingAlgorithm algorithm)
    {
        return algorithmMapper.selectMiningTrainingAlgorithmList(algorithm);
    }

    @Override
    public int insertMiningTrainingAlgorithm(MiningTrainingAlgorithm algorithm)
    {
        normalize(algorithm);
        validateVisibleCategories(algorithm);
        return algorithmMapper.insertMiningTrainingAlgorithm(algorithm);
    }

    @Override
    public int updateMiningTrainingAlgorithm(MiningTrainingAlgorithm algorithm)
    {
        if (algorithm == null || algorithm.getId() == null)
        {
            throw new ServiceException("请选择要编辑的算法");
        }
        if (StringUtils.isEmpty(algorithm.getAlgorithmName()))
        {
            throw new ServiceException("请输入算法名称");
        }
        validateVisibleCategories(algorithm);
        return algorithmMapper.updateMiningTrainingAlgorithm(algorithm);
    }

    @Override
    public int deleteMiningTrainingAlgorithmById(Long id)
    {
        return algorithmMapper.deleteMiningTrainingAlgorithmById(id);
    }

    @Override
    public MiningTrainingAlgorithm uploadAlgorithm(String algorithmName, String algorithmCode, Long datasetSceneId, String algorithmType,
            String datasetType, String framework, String versionNo, String entrypoint, String defaultParamsJson,
            String description, MultipartFile file, String createBy)
    {
        if (file == null || file.isEmpty())
        {
            throw new ServiceException("请上传算法包 ZIP 文件");
        }
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        if (!original.endsWith(".zip"))
        {
            throw new ServiceException("算法包仅支持 .zip 文件");
        }

        MiningTrainingAlgorithm visibleFields = new MiningTrainingAlgorithm();
        visibleFields.setAlgorithmName(algorithmName);
        visibleFields.setDatasetSceneId(datasetSceneId);
        visibleFields.setAlgorithmType(algorithmType);
        visibleFields.setDatasetType(datasetType);
        validateVisibleCategories(visibleFields);

        String effectiveEntrypoint = StringUtils.isEmpty(entrypoint) ? DEFAULT_ENTRYPOINT : entrypoint;
        AlgorithmManifest manifest = packageValidator.validate(file, effectiveEntrypoint);
        MiningFileRecord record = fileRecordService.uploadFile(file, "TRAINING_ALGORITHM_PACKAGE", null, createBy);
        MiningTrainingAlgorithm algorithm = new MiningTrainingAlgorithm();
        algorithm.setAlgorithmName(StringUtils.isEmpty(algorithmName) && !StringUtils.isEmpty(manifest.getName())
                ? manifest.getName() : algorithmName);
        algorithm.setAlgorithmCode(algorithmCode);
        algorithm.setDatasetSceneId(datasetSceneId);
        algorithm.setAlgorithmType(algorithmType);
        algorithm.setDatasetType(datasetType);
        algorithm.setFramework(!StringUtils.isEmpty(manifest.getFramework()) ? manifest.getFramework() : framework);
        algorithm.setVersionNo(versionNo);
        algorithm.setPackageFileId(record.getId());
        algorithm.setImageStatus(MiningConstants.TRAINING_IMAGE_PENDING);
        algorithm.setEntrypoint(!StringUtils.isEmpty(manifest.getEntrypoint()) ? manifest.getEntrypoint() : effectiveEntrypoint);
        algorithm.setDefaultParamsJson(!StringUtils.isEmpty(defaultParamsJson) ? defaultParamsJson
                : (manifest.hasManifest() ? manifestParser.toDefaultParamsJson(manifest) : null));
        algorithm.setStatus("ENABLED");
        algorithm.setDescription(description);
        algorithm.setCreateBy(createBy);
        normalize(algorithm);
        algorithmMapper.insertMiningTrainingAlgorithm(algorithm);
        return algorithmMapper.selectMiningTrainingAlgorithmById(algorithm.getId());
    }


    @Async("modelDeployExecutor")
    public void asyncBuildTrainingImage(Long algorithmId, Long packageFileId, String updateBy)
    {
        MiningTrainingAlgorithm building = new MiningTrainingAlgorithm();
        building.setId(algorithmId);
        building.setImageStatus(MiningConstants.TRAINING_IMAGE_BUILDING);
        building.setImageFailReason("");
        building.setUpdateBy(updateBy);
        algorithmMapper.updateMiningTrainingAlgorithm(building);
        try
        {
            MiningTrainingAlgorithm algorithm = algorithmMapper.selectMiningTrainingAlgorithmById(algorithmId);
            MiningFileRecord archive = fileRecordService.selectMiningFileRecordById(packageFileId);
            TrainingAlgorithmImageBuilder.BuildResult result = imageBuilder.build(algorithm, archive);
            MiningTrainingAlgorithm ready = new MiningTrainingAlgorithm();
            ready.setId(algorithmId);
            ready.setTrainingImageRef(result.getImageRef());
            ready.setImageStatus(MiningConstants.TRAINING_IMAGE_READY);
            ready.setImageFailReason("");
            ready.setUpdateBy(updateBy);
            algorithmMapper.updateMiningTrainingAlgorithm(ready);
        }
        catch (Exception e)
        {
            MiningTrainingAlgorithm failed = new MiningTrainingAlgorithm();
            failed.setId(algorithmId);
            failed.setImageStatus(MiningConstants.TRAINING_IMAGE_FAILED);
            failed.setImageFailReason(e.getMessage());
            failed.setUpdateBy(updateBy);
            algorithmMapper.updateMiningTrainingAlgorithm(failed);
        }
    }
    @Override
    public int changeStatus(Long id, String status, String updateBy)
    {
        MiningTrainingAlgorithm update = new MiningTrainingAlgorithm();
        update.setId(id);
        update.setStatus(status);
        update.setUpdateBy(updateBy);
        return algorithmMapper.updateMiningTrainingAlgorithm(update);
    }

    private void normalize(MiningTrainingAlgorithm algorithm)
    {
        if (StringUtils.isEmpty(algorithm.getAlgorithmName()))
        {
            throw new ServiceException("请输入算法名称");
        }
        if (StringUtils.isEmpty(algorithm.getAlgorithmCode()))
        {
            algorithm.setAlgorithmCode("ALG" + System.currentTimeMillis());
        }
        if (StringUtils.isEmpty(algorithm.getVersionNo()))
        {
            algorithm.setVersionNo("1.0.0");
        }
        if (StringUtils.isEmpty(algorithm.getEntrypoint()))
        {
            algorithm.setEntrypoint(DEFAULT_ENTRYPOINT);
        }
        if (StringUtils.isEmpty(algorithm.getStatus()))
        {
            algorithm.setStatus("ENABLED");
        }
    }

    private void validateVisibleCategories(MiningTrainingAlgorithm algorithm)
    {
        validateCategoryId(algorithm.getDatasetSceneId(), TYPE_SPECIALTY, "请选择专业");
        validateCategoryCode(algorithm.getAlgorithmType(), TYPE_SCENE, "请选择场景");
        validateCategoryCode(algorithm.getDatasetType(), TYPE_CATEGORY, "请选择类别");
    }

    private void validateCategoryId(Long id, String categoryType, String emptyMessage)
    {
        if (id == null)
        {
            throw new ServiceException(emptyMessage);
        }
        ResourceCategoryStandard standard = categoryStandardMapper.selectResourceCategoryStandardById(id);
        if (standard == null || !categoryType.equals(standard.getCategoryType()))
        {
            throw new ServiceException(emptyMessage + "，且必须来自系统资源分类标准");
        }
    }

    private void validateCategoryCode(String code, String categoryType, String emptyMessage)
    {
        if (StringUtils.isEmpty(code))
        {
            throw new ServiceException(emptyMessage);
        }
        ResourceCategoryStandard standard = categoryStandardMapper.selectByTypeAndCode(categoryType, code);
        if (standard == null)
        {
            throw new ServiceException(emptyMessage + "，且必须来自系统资源分类标准");
        }
    }
}


