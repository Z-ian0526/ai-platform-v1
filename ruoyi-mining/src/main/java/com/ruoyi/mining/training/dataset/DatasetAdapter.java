package com.ruoyi.mining.training.dataset;

import java.nio.file.Path;

public interface DatasetAdapter
{
    boolean supports(Path dataDir) throws Exception;

    PreparedDataset prepare(Path dataDir) throws Exception;
}
