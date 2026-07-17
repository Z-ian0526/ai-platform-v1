package com.ruoyi.mining.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;

import org.junit.jupiter.api.Test;

import com.ruoyi.mining.domain.MiningModelImage;

class DockerModelDeployServiceTest
{
    @Test
    void buildFullImageIgnoresArchivePlaceholderForLocalImage() throws Exception
    {
        MiningModelImage image = new MiningModelImage();
        image.setRegistry("local");
        image.setProject("archive");
        image.setImageName("yolov8-detector");
        image.setTag("1.0.0");
        image.setDigest("sha256:test");

        DockerModelDeployService service = new DockerModelDeployService();
        Method method = DockerModelDeployService.class.getDeclaredMethod("buildFullImage", MiningModelImage.class);
        method.setAccessible(true);

        assertEquals("yolov8-detector:1.0.0", method.invoke(service, image));
    }

    @Test
    void buildFullImageKeepsArchiveNamespaceForManualLocalImage() throws Exception
    {
        MiningModelImage image = new MiningModelImage();
        image.setRegistry("local");
        image.setProject("archive");
        image.setImageName("yolov8-detector");
        image.setTag("1.0.0");

        DockerModelDeployService service = new DockerModelDeployService();
        Method method = DockerModelDeployService.class.getDeclaredMethod("buildFullImage", MiningModelImage.class);
        method.setAccessible(true);

        assertEquals("archive/yolov8-detector:1.0.0", method.invoke(service, image));
    }

    @Test
    void pullFailureMessageExplainsInsecureRegistryForHttpsEof() throws Exception
    {
        DockerCommandExecutor.CommandResult command = new DockerCommandExecutor.CommandResult();
        command.setExitCode(1);
        command.setCommand("docker pull 192.168.105.126/mining/yolov8-detector:v1.0");
        command.setStderr("Error response from daemon: failed to resolve reference "
                + "\"192.168.105.126/mining/yolov8-detector:v1.0\": failed to do request: "
                + "Head \"https://192.168.105.126/v2/mining/yolov8-detector/manifests/v1.0\": EOF");

        DockerModelDeployService service = new DockerModelDeployService();
        Method method = DockerModelDeployService.class.getDeclaredMethod(
                "pullFailureMessage", DockerCommandExecutor.CommandResult.class, String.class);
        method.setAccessible(true);

        String message = (String) method.invoke(service,
                command, "192.168.105.126/mining/yolov8-detector:v1.0");

        assertTrue(message.contains("insecure-registries"));
        assertTrue(message.contains("192.168.105.126"));
        assertTrue(message.contains("docker pull 192.168.105.126/mining/yolov8-detector:v1.0"));
    }
}
