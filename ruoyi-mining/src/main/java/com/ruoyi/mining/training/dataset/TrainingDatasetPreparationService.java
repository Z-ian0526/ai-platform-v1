package com.ruoyi.mining.training.dataset;

import java.nio.file.Path;
import java.util.List;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.mining.training.manifest.AlgorithmManifest;

@Service
public class TrainingDatasetPreparationService
{
    private final List<DatasetAdapter> adapters;

    public TrainingDatasetPreparationService(List<DatasetAdapter> adapters)
    {
        this.adapters = adapters;
    }

    public PreparedDataset prepare(Path dataDir, AlgorithmManifest manifest) throws Exception
    {
        for (DatasetAdapter adapter : adapters)
        {
            if (adapter.supports(dataDir))
            {
                PreparedDataset prepared = adapter.prepare(dataDir);
                validateCompatibility(prepared, manifest);
                return prepared;
            }
        }
        throw new ServiceException("Unsupported training dataset under " + dataDir
                + ". Please upload a dataset format accepted by the algorithm package.");
    }

    private void validateCompatibility(PreparedDataset prepared, AlgorithmManifest manifest)
    {
        if (manifest == null || !manifest.hasManifest())
        {
            return;
        }
        if (!StringUtils.isEmpty(manifest.getTaskType())
                && !manifest.getTaskType().equalsIgnoreCase(prepared.getProfile().getTaskType()))
        {
            throw new ServiceException("Algorithm taskType " + manifest.getTaskType()
                    + " does not match dataset taskType " + prepared.getProfile().getTaskType());
        }
        if (!manifest.getAcceptedFormats().isEmpty()
                && !manifest.getAcceptedFormats().contains(prepared.getProfile().getFormat()))
        {
            throw new ServiceException("Dataset format " + prepared.getProfile().getFormat()
                    + " is not accepted by this algorithm. Accepted formats: " + manifest.getAcceptedFormats());
        }
    }
}
