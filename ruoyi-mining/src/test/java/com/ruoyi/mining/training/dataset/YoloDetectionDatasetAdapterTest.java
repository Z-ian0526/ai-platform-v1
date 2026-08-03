package com.ruoyi.mining.training.dataset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class YoloDetectionDatasetAdapterTest
{
    private final YoloDetectionDatasetAdapter adapter = new YoloDetectionDatasetAdapter();

    @TempDir
    Path tempDir;

    @Test
    void generatedYamlUsesContainerDataPathForNestedYoloRoot() throws Exception
    {
        Path datasetRoot = tempDir.resolve("coco128");
        Files.createDirectories(datasetRoot.resolve("images").resolve("train2017"));
        Files.createDirectories(datasetRoot.resolve("labels").resolve("train2017"));
        Files.writeString(datasetRoot.resolve("images").resolve("train2017").resolve("sample.jpg"), "image");

        PreparedDataset prepared = adapter.prepare(tempDir);

        String yaml = Files.readString(prepared.getDatasetConfig(), StandardCharsets.UTF_8);
        assertTrue(yaml.contains("path: /workspace/data/coco128\n"));
        assertTrue(yaml.contains("train: images/train2017\n"));
        assertTrue(yaml.contains("val: images/train2017\n"));
        assertFalse(yaml.contains(tempDir.toString()));
        assertFalse(yaml.contains("\\"));
    }
}
