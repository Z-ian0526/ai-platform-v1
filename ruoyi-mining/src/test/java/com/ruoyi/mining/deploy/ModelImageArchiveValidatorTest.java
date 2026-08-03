package com.ruoyi.mining.deploy;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class ModelImageArchiveValidatorTest
{
    private final ModelImageArchiveValidator validator = new ModelImageArchiveValidator();

    @Test
    void rejectsInteractiveBaseImage()
    {
        String inspect = "[{\"Id\":\"sha256:base\",\"Config\":{\"Cmd\":[\"/bin/bash\"]}}]";

        ModelImageArchiveValidator.ValidationResult result =
                validator.inspectServingImage("ultralytics/ultralytics:latest-cpu", inspect, 8000);

        assertFalse(result.isValid());
        assertTrue(result.getRejectReason().contains("/bin/bash"));
    }

    @Test
    void acceptsHttpServingImage()
    {
        String inspect = "[{\"Id\":\"sha256:serving\",\"Config\":{\"Cmd\":[\"uvicorn\",\"app:app\",\"--host\",\"0.0.0.0\",\"--port\",\"8000\"],\"ExposedPorts\":{\"8000/tcp\":{}}}}]";

        ModelImageArchiveValidator.ValidationResult result =
                validator.inspectServingImage("mining/yolo-serving:1.0.0", inspect, 8000);

        assertTrue(result.isValid());
        assertTrue(result.getExposedPorts().contains("8000/tcp"));
    }
}
