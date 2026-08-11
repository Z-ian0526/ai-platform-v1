package com.ruoyi.mining.service.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.domain.MiningTrainingAlgorithm;

class TrainingOutputValidationTest
{
    private final MiningTrainingJobServiceImpl service = new MiningTrainingJobServiceImpl();

    @TempDir
    Path tempDir;

    @Test
    void rejectsOutputWithOnlyTrainLog() throws Exception
    {
        Files.writeString(tempDir.resolve("train.log"), "log only");

        assertThrows(ServiceException.class, () -> invokeValidate(tempDir));
    }

    @Test
    void rejectsOutputWithoutModelFile() throws Exception
    {
        Files.writeString(tempDir.resolve("metrics.json"), "{}");

        assertThrows(ServiceException.class, () -> invokeValidate(tempDir));
    }

    @Test
    void acceptsOutputWithModelFile() throws Exception
    {
        Files.writeString(tempDir.resolve("metrics.json"), "{}");
        Files.writeString(tempDir.resolve("best.pt"), "weights");

        assertDoesNotThrow(() -> invokeValidate(tempDir));
    }

    @Test
    void acceptsOutputMatchingDeclaredNestedPattern() throws Exception
    {
        Path weightsDir = tempDir.resolve("runs").resolve("train").resolve("weights");
        Files.createDirectories(weightsDir);
        Files.writeString(tempDir.resolve("metrics.json"), "{}");
        Files.writeString(weightsDir.resolve("best.pt"), "weights");

        assertDoesNotThrow(() -> invokeValidate(tempDir, algorithmWithPatterns("runs/**/weights/best.pt")));
    }

    private void invokeValidate(Path outputDir)
    {
        invokeValidate(outputDir, algorithmWithPatterns("best.pt"));
    }

    private void invokeValidate(Path outputDir, MiningTrainingAlgorithm algorithm)
    {
        ReflectionTestUtils.invokeMethod(service, "validateTrainingOutput", outputDir, algorithm);
    }

    private MiningTrainingAlgorithm algorithmWithPatterns(String pattern)
    {
        MiningTrainingAlgorithm algorithm = new MiningTrainingAlgorithm();
        algorithm.setDefaultParamsJson("{\"modelPatterns\":[\"" + pattern + "\"]}");
        return algorithm;
    }
}
