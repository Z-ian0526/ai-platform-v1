package com.ruoyi.mining.training.manifest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.exception.ServiceException;

class AlgorithmPackageValidatorTest
{
    private AlgorithmPackageValidator validator;

    @BeforeEach
    void setUp()
    {
        validator = new AlgorithmPackageValidator();
        ReflectionTestUtils.setField(validator, "manifestParser", new AlgorithmManifestParser());
    }

    @Test
    void acceptsValidPackage() throws Exception
    {
        Map<String, String> entries = new LinkedHashMap<>();
        entries.put("algorithm.yaml", validAlgorithmYaml());
        entries.put("train.py", "print('ok')\n");

        assertDoesNotThrow(() -> validator.validate(zipFile(entries), "python train.py"));
    }

    @Test
    void rejectsUnsafeEntryPath() throws Exception
    {
        Map<String, String> entries = new LinkedHashMap<>();
        entries.put("../train.py", "print('bad')\n");

        assertThrows(ServiceException.class, () -> validator.validate(zipFile(entries), "python train.py"));
    }

    @Test
    void rejectsEmptyZip() throws Exception
    {
        assertThrows(ServiceException.class, () -> validator.validate(zipFile(new LinkedHashMap<>()), "python train.py"));
    }

    @Test
    void rejectsMissingPythonEntrypointScript() throws Exception
    {
        Map<String, String> entries = new LinkedHashMap<>();
        entries.put("algorithm.yaml", validAlgorithmYaml());
        entries.put("README.md", "demo\n");

        assertThrows(ServiceException.class, () -> validator.validate(zipFile(entries), "python train.py"));
    }

    @Test
    void rejectsFilesUnderRuntimeDataOrOutputDirectories() throws Exception
    {
        Map<String, String> entries = new LinkedHashMap<>();
        entries.put("algorithm.yaml", validAlgorithmYaml());
        entries.put("train.py", "print('ok')\n");
        entries.put("data/sample.txt", "dataset belongs to runtime mount\n");

        assertThrows(ServiceException.class, () -> validator.validate(zipFile(entries), "python train.py"));
    }

    @Test
    void rejectsInvalidJsonManifest() throws Exception
    {
        Map<String, String> entries = new LinkedHashMap<>();
        entries.put("algorithm.yaml", validAlgorithmYaml());
        entries.put("training-manifest.json", "{");
        entries.put("train.py", "print('ok')\n");

        assertThrows(ServiceException.class, () -> validator.validate(zipFile(entries), "python train.py"));
    }

    @Test
    void rejectsInvalidYamlManifest() throws Exception
    {
        Map<String, String> entries = new LinkedHashMap<>();
        entries.put("algorithm.yaml", "name: demo\nthis is not a supported manifest line\n");
        entries.put("train.py", "print('ok')\n");

        assertThrows(ServiceException.class, () -> validator.validate(zipFile(entries), "python train.py"));
    }

    @Test
    void acceptsPackageWithoutAlgorithmYamlWhenFormEntrypointIsValid() throws Exception
    {
        Map<String, String> entries = new LinkedHashMap<>();
        entries.put("train.py", "print('ok')\n");

        assertDoesNotThrow(() -> validator.validate(zipFile(entries), "python train.py"));
    }

    @Test
    void rejectsWrongRuntimeDirectories() throws Exception
    {
        Map<String, String> entries = new LinkedHashMap<>();
        entries.put("algorithm.yaml", validAlgorithmYaml().replace("/workspace/data", "data"));
        entries.put("train.py", "print('ok')\n");

        assertThrows(ServiceException.class, () -> validator.validate(zipFile(entries), "python train.py"));
    }

    @Test
    void acceptsLegacyModelPatternsWithoutRuntimeContract() throws Exception
    {
        Map<String, String> entries = new LinkedHashMap<>();
        entries.put("algorithm.yaml", ""
                + "name: demo\n"
                + "entrypoint: python train.py\n"
                + "modelPatterns:\n"
                + "  - best.pt\n");
        entries.put("train.py", "print('ok')\n");

        assertDoesNotThrow(() -> validator.validate(zipFile(entries), "python train.py"));
    }

    @Test
    void rejectsMissingEntrypoint() throws Exception
    {
        Map<String, String> entries = new LinkedHashMap<>();
        entries.put("train.py", "print('ok')\n");

        assertThrows(ServiceException.class, () -> validator.validate(zipFile(entries), ""));
    }

    private String validAlgorithmYaml()
    {
        return ""
                + "name: demo\n"
                + "entrypoint: python train.py\n"
                + "runtimeContract:\n"
                + "  dataDir: /workspace/data\n"
                + "  outputDir: /workspace/output\n"
                + "outputs:\n"
                + "  required:\n"
                + "    - type: model\n"
                + "      patterns:\n"
                + "        - best.pt\n";
    }

    private MultipartFile zipFile(Map<String, String> entries) throws Exception
    {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(out, StandardCharsets.UTF_8))
        {
            for (Map.Entry<String, String> entry : entries.entrySet())
            {
                zip.putNextEntry(new ZipEntry(entry.getKey()));
                zip.write(entry.getValue().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        }
        return new MockMultipartFile("file", "algorithm.zip", "application/zip", out.toByteArray());
    }
}
