package com.ruoyi.mining.training;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningFileRecord;
import com.ruoyi.mining.domain.MiningTrainingAlgorithm;
import com.ruoyi.mining.mapper.MiningTrainingAlgorithmMapper;
import com.ruoyi.mining.service.IMiningFileRecordService;
import com.ruoyi.mining.service.impl.DockerCommandExecutor;

@Component
public class TrainingImageEnsureService
{
    public static final String IMAGE_ERROR_PREFIX = "Training image environment error: ";

    private static final Map<Long, Object> BUILD_LOCKS = new ConcurrentHashMap<>();

    @Autowired
    private MiningTrainingAlgorithmMapper algorithmMapper;

    @Autowired
    private IMiningFileRecordService fileRecordService;

    @Autowired
    private TrainingAlgorithmImageBuilder imageBuilder;

    @Autowired
    private DockerCommandExecutor dockerCommandExecutor;

    public MiningTrainingAlgorithm ensureReady(Long algorithmId, String updateBy, Consumer<String> logger)
    {
        if (algorithmId == null)
        {
            throw imageError("Training algorithm is required");
        }
        Object lock = BUILD_LOCKS.computeIfAbsent(algorithmId, key -> new Object());
        try
        {
            synchronized (lock)
            {
                MiningTrainingAlgorithm algorithm = algorithmMapper.selectMiningTrainingAlgorithmById(algorithmId);
                if (algorithm == null || "DELETED".equals(algorithm.getStatus()))
                {
                    throw imageError("Training algorithm does not exist");
                }
                if (!"ENABLED".equals(algorithm.getStatus()))
                {
                    throw imageError("Training algorithm is not enabled");
                }
                if (isReadyAndPresent(algorithm))
                {
                    log(logger, "Using cached training image: " + algorithm.getTrainingImageRef());
                    return algorithm;
                }
                if (MiningConstants.TRAINING_IMAGE_READY.equals(algorithm.getImageStatus())
                        && !StringUtils.isEmpty(algorithm.getTrainingImageRef()))
                {
                    log(logger, "Training image record is READY but Docker image is missing, rebuilding: "
                            + algorithm.getTrainingImageRef());
                }
                else
                {
                    log(logger, "Building training image for algorithm " + algorithm.getId());
                }

                MiningFileRecord archive = fileRecordService.selectMiningFileRecordById(algorithm.getPackageFileId());
                if (archive == null || StringUtils.isEmpty(archive.getObjectKey()))
                {
                    throw imageError("Training algorithm package file is missing");
                }
                markBuilding(algorithm.getId(), updateBy);
                try
                {
                    TrainingAlgorithmImageBuilder.BuildResult result = imageBuilder.build(algorithm, archive);
                    MiningTrainingAlgorithm ready = new MiningTrainingAlgorithm();
                    ready.setId(algorithm.getId());
                    ready.setTrainingImageRef(result.getImageRef());
                    ready.setImageStatus(MiningConstants.TRAINING_IMAGE_READY);
                    ready.setImageFailReason("");
                    ready.setUpdateBy(updateBy);
                    algorithmMapper.updateMiningTrainingAlgorithm(ready);
                    log(logger, "Training image ready: " + result.getImageRef());
                    return algorithmMapper.selectMiningTrainingAlgorithmById(algorithm.getId());
                }
                catch (Exception e)
                {
                    markFailed(algorithm.getId(), updateBy, e.getMessage());
                    throw imageError(e.getMessage());
                }
            }
        }
        finally
        {
            BUILD_LOCKS.remove(algorithmId, lock);
        }
    }

    public static boolean isImageError(String message)
    {
        return message != null && message.startsWith(IMAGE_ERROR_PREFIX);
    }

    private boolean isReadyAndPresent(MiningTrainingAlgorithm algorithm)
    {
        if (!MiningConstants.TRAINING_IMAGE_READY.equals(algorithm.getImageStatus())
                || StringUtils.isEmpty(algorithm.getTrainingImageRef()))
        {
            return false;
        }
        DockerCommandExecutor.CommandResult inspect = dockerCommandExecutor.execute(
                60, "docker", "image", "inspect", "-f", "{{.Id}}", algorithm.getTrainingImageRef());
        return inspect.getExitCode() == 0;
    }

    private void markBuilding(Long algorithmId, String updateBy)
    {
        MiningTrainingAlgorithm update = new MiningTrainingAlgorithm();
        update.setId(algorithmId);
        update.setImageStatus(MiningConstants.TRAINING_IMAGE_BUILDING);
        update.setImageFailReason("");
        update.setUpdateBy(updateBy);
        algorithmMapper.updateMiningTrainingAlgorithm(update);
    }

    private void markFailed(Long algorithmId, String updateBy, String reason)
    {
        MiningTrainingAlgorithm update = new MiningTrainingAlgorithm();
        update.setId(algorithmId);
        update.setImageStatus(MiningConstants.TRAINING_IMAGE_FAILED);
        update.setImageFailReason(reason);
        update.setUpdateBy(updateBy);
        algorithmMapper.updateMiningTrainingAlgorithm(update);
    }

    private ServiceException imageError(String reason)
    {
        String message = StringUtils.isEmpty(reason) ? "unknown error" : reason;
        if (isImageError(message))
        {
            return new ServiceException(message);
        }
        return new ServiceException(IMAGE_ERROR_PREFIX + message);
    }

    private void log(Consumer<String> logger, String message)
    {
        if (logger != null)
        {
            logger.accept(message);
        }
    }
}
