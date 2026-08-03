package com.ruoyi.mining.service.impl;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.domain.MiningModelIoTemplate;
import com.ruoyi.mining.mapper.MiningModelIoTemplateMapper;
import com.ruoyi.mining.service.IMiningModelIoTemplateService;

@Service
public class MiningModelIoTemplateServiceImpl implements IMiningModelIoTemplateService
{
    @Autowired
    private MiningModelIoTemplateMapper mapper;

    @Autowired
    private ModelSchemaNormalizer modelSchemaNormalizer;

    @Override
    public MiningModelIoTemplate getTemplate(Long modelId)
    {
        return mapper.selectTemplateByModelId(modelId);
    }

    @Override
    public int saveOrUpdate(MiningModelIoTemplate template)
    {
        template.setInputSchema(modelSchemaNormalizer.normalize(template.getInputSchema(), "输入"));
        template.setOutputSchema(modelSchemaNormalizer.normalize(template.getOutputSchema(), "输出"));
        validateSchema(template.getInputSchema(), "输入");
        validateSchema(template.getOutputSchema(), "输出");
        MiningModelIoTemplate existing = mapper.selectTemplateByModelId(template.getModelId());
        if (existing != null)
        {
            template.setId(existing.getId());
            return mapper.updateMiningModelIoTemplate(template);
        }
        return mapper.insertMiningModelIoTemplate(template);
    }

    private void validateSchema(String schemaText, String schemaName)
    {
        if (schemaText == null || schemaText.trim().isEmpty() || "{}".equals(schemaText.trim()))
        {
            return;
        }
        try
        {
            JSONObject schema = JSON.parseObject(schemaText);
            validateSchemaNode(schema, schemaName + " Schema");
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

    private void validateSchemaNode(JSONObject schema, String path)
    {
        String type = schema.getString("type");
        if (type == null || type.trim().isEmpty())
        {
            throw new ServiceException(path + " 缺少 type");
        }
        validateGuideText(schema.getString("title"), path + ".title");
        validateGuideText(schema.getString("description"), path + ".description");
        validateGuideText(schema.getString("placeholder"), path + ".placeholder");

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
                    validateSchemaNode((JSONObject) entry.getValue(), path + "." + entry.getKey());
                }
            }
        }
        else if ("array".equals(type))
        {
            JSONObject items = schema.getJSONObject("items");
            if (items == null)
            {
                throw new ServiceException(path + " 为 array 时必须包含 items");
            }
            validateSchemaNode(items, path + ".items");
            JSONArray labels = schema.getJSONArray("x-item-labels");
            if (labels != null)
            {
                for (int i = 0; i < labels.size(); i++)
                {
                    validateGuideText(labels.getString(i), path + ".x-item-labels[" + i + "]");
                }
            }
        }
    }

    private void validateGuideText(String value, String path)
    {
        if (value != null && value.trim().matches("\\?+"))
        {
            throw new ServiceException(path + " 内容已乱码，请重新填写");
        }
    }
}
