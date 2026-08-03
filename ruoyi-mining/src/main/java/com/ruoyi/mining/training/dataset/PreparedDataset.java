package com.ruoyi.mining.training.dataset;

import java.nio.file.Path;

public class PreparedDataset
{
    private final DatasetProfile profile;
    private final Path datasetDir;
    private final Path datasetConfig;

    public PreparedDataset(DatasetProfile profile, Path datasetDir, Path datasetConfig)
    {
        this.profile = profile;
        this.datasetDir = datasetDir;
        this.datasetConfig = datasetConfig;
    }

    public DatasetProfile getProfile() { return profile; }
    public Path getDatasetDir() { return datasetDir; }
    public Path getDatasetConfig() { return datasetConfig; }
}
