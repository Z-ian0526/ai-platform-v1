package com.ruoyi.mining.deploy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ModelImageRefParserTest
{
    private final ModelImageRefParser parser = new ModelImageRefParser();

    @Test
    void parseStructureSupportsLocalShortImage()
    {
        ModelImageRefParser.ImageRef imageRef = parser.parseStructure("yolov8-40:1.0.0");

        assertEquals("local", imageRef.getRegistry());
        assertEquals("", imageRef.getProject());
        assertEquals("yolov8-40", imageRef.getImageName());
        assertEquals("1.0.0", imageRef.getTag());
    }

    @Test
    void parseStructureSupportsLocalNamespacedImage()
    {
        ModelImageRefParser.ImageRef imageRef = parser.parseStructure("mining/yolov8-40:1.0.0");

        assertEquals("local", imageRef.getRegistry());
        assertEquals("mining", imageRef.getProject());
        assertEquals("yolov8-40", imageRef.getImageName());
        assertEquals("1.0.0", imageRef.getTag());
    }

    @Test
    void parseStructureSupportsRemoteRegistryImage()
    {
        ModelImageRefParser.ImageRef imageRef = parser.parseStructure("registry.example.com/mining/yolov8-40:1.0.0");

        assertEquals("registry.example.com", imageRef.getRegistry());
        assertEquals("mining", imageRef.getProject());
        assertEquals("yolov8-40", imageRef.getImageName());
        assertEquals("1.0.0", imageRef.getTag());
    }

    @Test
    void parseOnlyValidatesStructureForRemoteImage()
    {
        ModelImageRefParser.ImageRef imageRef = parser.parse("192.168.105.126/mining/yolov8-detector:v1.0");

        assertEquals("192.168.105.126", imageRef.getRegistry());
        assertEquals("mining", imageRef.getProject());
        assertEquals("yolov8-detector", imageRef.getImageName());
        assertEquals("v1.0", imageRef.getTag());
    }
}
