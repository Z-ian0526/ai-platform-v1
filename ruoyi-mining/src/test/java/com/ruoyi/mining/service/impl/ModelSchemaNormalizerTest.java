package com.ruoyi.mining.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;

class ModelSchemaNormalizerTest
{
    private final ModelSchemaNormalizer normalizer = new ModelSchemaNormalizer();

    @Test
    void fillsMissingArrayItemsByFieldName()
    {
        String schema = "{"
                + "\"type\":\"object\","
                + "\"properties\":{"
                + "\"detections\":{\"type\":\"array\",\"items\":{\"type\":\"object\",\"properties\":{"
                + "\"bbox\":{\"type\":\"array\",\"title\":\"检测框\"}"
                + "}}}"
                + "}"
                + "}";

        JSONObject normalized = JSON.parseObject(normalizer.normalize(schema, "输出"));
        JSONObject bbox = normalized.getJSONObject("properties")
                .getJSONObject("detections")
                .getJSONObject("items")
                .getJSONObject("properties")
                .getJSONObject("bbox");

        assertEquals("number", bbox.getJSONObject("items").getString("type"));
    }

    @Test
    void keepsExistingArrayItems()
    {
        String schema = "{\"type\":\"object\",\"properties\":{\"labels\":{\"type\":\"array\",\"items\":{\"type\":\"string\"}}}}";

        JSONObject normalized = JSON.parseObject(normalizer.normalize(schema, "输出"));

        assertEquals("string", normalized.getJSONObject("properties")
                .getJSONObject("labels")
                .getJSONObject("items")
                .getString("type"));
    }

    @Test
    void emptySchemaNormalizesToEmptyObject()
    {
        assertTrue(JSON.parseObject(normalizer.normalize("", "输入")).isEmpty());
    }
}
