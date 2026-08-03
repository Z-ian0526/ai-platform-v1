package com.ruoyi.mining.training.manifest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import com.alibaba.fastjson2.JSONObject;

class AlgorithmManifestParserTest
{
    private final AlgorithmManifestParser parser = new AlgorithmManifestParser();

    @Test
    void parsesYamlInferenceConfigIntoDefaultParams() throws Exception
    {
        String yaml = """
                schemaVersion: 1
                name: yolo-object-detection
                taskType: OBJECT_DETECTION
                framework: ULTRALYTICS
                entrypoint: python train.py
                inference:
                  mode: yolo_cli
                  entrypoint: predict.py
                  input:
                    imageField: image
                    thresholdField: threshold
                  artifact:
                    weightsPatterns:
                      - best.pt
                      - runs/**/weights/best.pt
                  output:
                    format: detections
                """;

        AlgorithmManifest manifest = parser.parse(zipFile("algorithm.yaml", yaml));
        JSONObject defaults = JSONObject.parseObject(parser.toDefaultParamsJson(manifest));
        JSONObject inference = defaults.getJSONObject("inference");

        assertNotNull(inference);
        assertEquals("yolo_cli", inference.getString("mode"));
        assertEquals("image", inference.getJSONObject("input").getString("imageField"));
        assertTrue(inference.getJSONObject("artifact").getJSONArray("weightsPatterns").contains("best.pt"));
    }

    @Test
    void parsesJsonInferenceConfigIntoDefaultParams() throws Exception
    {
        String json = """
                {
                  "name": "onnx-classifier",
                  "taskType": "IMAGE_CLASSIFICATION",
                  "framework": "ONNX",
                  "inference": {
                    "mode": "onnx",
                    "artifact": { "weightsPatterns": ["model.onnx"] }
                  }
                }
                """;

        AlgorithmManifest manifest = parser.parse(zipFile("training-manifest.json", json));
        JSONObject defaults = JSONObject.parseObject(parser.toDefaultParamsJson(manifest));

        assertEquals("onnx", defaults.getJSONObject("inference").getString("mode"));
        assertEquals("model.onnx", defaults.getJSONObject("inference")
                .getJSONObject("artifact").getJSONArray("weightsPatterns").getString(0));
    }

    private MockMultipartFile zipFile(String entryName, String content) throws Exception
    {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(out, StandardCharsets.UTF_8))
        {
            zip.putNextEntry(new ZipEntry(entryName));
            zip.write(content.getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
        }
        return new MockMultipartFile("file", "algorithm.zip", "application/zip", out.toByteArray());
    }
}