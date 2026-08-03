package com.ruoyi.mining.service.impl;

import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.exception.ServiceException;

@Component
public class ModelSchemaNormalizer
{
    public String normalize(String schemaText, String schemaName)
    {
        if (schemaText == null || schemaText.trim().isEmpty() || "{}".equals(schemaText.trim()))
        {
            return "{}";
        }
        try
        {
            JSONObject schema = JSON.parseObject(schemaText);
            normalizeNode(schema, "");
            return JSON.toJSONString(schema);
        }
        catch (ServiceException e)
        {
            throw e;
        }
        catch (Exception e)
        {
            throw new ServiceException(schemaName + " Schema 必须是合法的 JSON 对象");
        }
    }

    private void normalizeNode(JSONObject schema, String fieldName)
    {
        if (schema == null)
        {
            return;
        }

        String type = schema.getString("type");
        if ("object".equals(type))
        {
            JSONObject properties = schema.getJSONObject("properties");
            if (properties == null)
            {
                return;
            }
            for (Map.Entry<String, Object> entry : properties.entrySet())
            {
                if (entry.getValue() instanceof JSONObject)
                {
                    normalizeNode((JSONObject) entry.getValue(), entry.getKey());
                }
            }
        }
        else if ("array".equals(type))
        {
            JSONObject items = schema.getJSONObject("items");
            if (items == null)
            {
                items = inferredItems(fieldName);
                schema.put("items", items);
            }
            normalizeNode(items, fieldName + "[]");
        }
    }

    private JSONObject inferredItems(String fieldName)
    {
        JSONObject items = new JSONObject();
        String name = fieldName == null ? "" : fieldName.toLowerCase(Locale.ROOT);
        if (name.contains("bbox") || name.contains("box") || name.contains("point")
                || name.contains("score") || name.contains("confidence")
                || name.contains("prob") || name.contains("feature"))
        {
            items.put("type", "number");
        }
        else if (name.contains("label") || name.contains("name") || name.contains("tag")
                || name.contains("text"))
        {
            items.put("type", "string");
        }
        else if (name.contains("detection") || name.contains("prediction")
                || name.contains("class") || name.contains("item"))
        {
            items.put("type", "object");
            items.put("properties", new JSONObject());
        }
        else
        {
            items.put("type", "string");
        }
        return items;
    }
}
