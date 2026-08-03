package com.ruoyi.mining.training.dataset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CocoDetectionDatasetAdapterTest
{
    private final CocoDetectionDatasetAdapter adapter = new CocoDetectionDatasetAdapter();

    @TempDir
    Path tempDir;

    @Test
    void convertedYamlUsesContainerDataPath() throws Exception
    {
        Path image = tempDir.resolve("sample.png");
        ImageIO.write(new BufferedImage(20, 10, BufferedImage.TYPE_INT_RGB), "png", image.toFile());
        Files.writeString(tempDir.resolve("annotations.json"), "{"
                + "\"images\":[{\"id\":1,\"file_name\":\"sample.png\"}],"
                + "\"categories\":[{\"id\":7,\"name\":\"target\"}],"
                + "\"annotations\":[{\"image_id\":1,\"category_id\":7,\"bbox\":[1,2,5,4]}]"
                + "}", StandardCharsets.UTF_8);

        PreparedDataset prepared = adapter.prepare(tempDir);

        String yaml = Files.readString(prepared.getDatasetConfig(), StandardCharsets.UTF_8);
        assertTrue(yaml.contains("path: /workspace/data\n"));
        assertTrue(yaml.contains("train: images/train\n"));
        assertTrue(yaml.contains("val: images/train\n"));
        assertTrue(Files.exists(tempDir.resolve("labels").resolve("train").resolve("sample.txt")));
        assertFalse(yaml.contains(tempDir.toString()));
        assertFalse(yaml.contains("\\"));
    }
}
