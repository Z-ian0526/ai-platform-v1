package com.ruoyi.mining.service.impl;

import java.util.Date;
import java.util.Map;
import java.util.UUID;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningModel;
import com.ruoyi.mining.domain.MiningModelApiConfig;
import com.ruoyi.mining.domain.MiningModelCallLog;
import com.ruoyi.mining.service.IMiningModelApiConfigService;
import com.ruoyi.mining.service.IMiningModelCallLogService;
import com.ruoyi.mining.service.IMiningModelService;

@Service
public class ModelApiTestService
{
    private static final Logger log = LoggerFactory.getLogger(ModelApiTestService.class);
    private static final String CALL_SOURCE_PLATFORM_TEST = "PLATFORM_TEST";
    private final RestTemplate restTemplate = new RestTemplate();

    @Autowired
    private IMiningModelService modelService;

    @Autowired
    private IMiningModelApiConfigService apiConfigService;

    @Autowired
    private IMiningModelCallLogService callLogService;

    public MiningModelCallLog testModel(Long modelId, String inputJson, String caller)
    {
        long startMs = System.currentTimeMillis();

        modelService.syncRuntimeStatus(modelId, false, caller);
        MiningModel model = modelService.selectMiningModelById(modelId);
        if (model == null || !MiningConstants.MODEL_STATUS_RUNNING.equals(model.getDeployStatus()))
        {
            throw new ServiceException("模型服务未运行或 API 地址不存在。");
        }
        Long versionId = model != null ? model.getCurrentVersionId() : null;

        MiningModelApiConfig apiConfig = apiConfigService.getConfig(modelId);
        if (apiConfig == null || apiConfig.getApiUrl() == null || apiConfig.getApiUrl().isEmpty()
                || !"ENABLED".equals(apiConfig.getStatus()))
        {
            throw new ServiceException("模型服务未运行或 API 地址不存在。");
        }

        MiningModelCallLog callLog = new MiningModelCallLog();
        callLog.setRequestId("REQ-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        callLog.setModelId(modelId);
        callLog.setVersionId(versionId);
        callLog.setCaller(caller);
        callLog.setCallSource(CALL_SOURCE_PLATFORM_TEST);
        callLog.setRequestBody(inputJson);
        callLog.setApiUrl(apiConfig.getApiUrl());

        try
        {
            HttpHeaders headers = buildHeaders(apiConfig.getRequestTemplate());
            HttpEntity<String> entity = new HttpEntity<>(
                    "GET".equalsIgnoreCase(apiConfig.getMethod()) ? null : inputJson, headers);

            HttpMethod method = "GET".equalsIgnoreCase(apiConfig.getMethod())
                    ? HttpMethod.GET : HttpMethod.POST;
            ResponseEntity<String> response = restTemplate.exchange(
                    apiConfig.getApiUrl(), method, entity, String.class);

            long costMs = System.currentTimeMillis() - startMs;
            callLog.setStatus("SUCCESS");
            callLog.setStatusCode(response.getStatusCode().value());
            callLog.setResponseBody(response.getBody());
            callLog.setDurationMs(costMs);
            callLog.setErrorMessage(null);
            log.info("API test {}: HTTP {} success, cost={}ms",
                    callLog.getRequestId(), response.getStatusCode().value(), costMs);
        }
        catch (RestClientResponseException e)
        {
            long costMs = System.currentTimeMillis() - startMs;
            String errMsg = trimError(e.getMessage());
            callLog.setStatus("FAILED");
            callLog.setStatusCode(e.getStatusCode().value());
            callLog.setResponseBody(e.getResponseBodyAsString());
            callLog.setDurationMs(costMs);
            callLog.setErrorMessage(errMsg);
            log.warn("API test {}: HTTP {} failed: {}",
                    callLog.getRequestId(), e.getStatusCode().value(), errMsg);
        }
        catch (Exception e)
        {
            long costMs = System.currentTimeMillis() - startMs;
            String errMsg = trimError(e.getMessage());
            callLog.setStatus("FAILED");
            callLog.setStatusCode(null);
            callLog.setResponseBody(null);
            callLog.setDurationMs(costMs);
            callLog.setErrorMessage(errMsg);
            log.warn("API test {}: HTTP call failed: {}", callLog.getRequestId(), errMsg);
        }

        callLog.setCreatedTime(new Date());
        callLogService.create(callLog);

        return callLog;
    }

    private String trimError(String errMsg)
    {
        if (errMsg != null && errMsg.length() > 800)
        {
            return errMsg.substring(0, 800);
        }
        return errMsg;
    }

    private HttpHeaders buildHeaders(String headerJson)
    {
        HttpHeaders headers = new HttpHeaders();
        if (headerJson != null && !headerJson.trim().isEmpty())
        {
            JSONObject parsed = JSON.parseObject(headerJson);
            for (Map.Entry<String, Object> entry : parsed.entrySet())
            {
                if (entry.getKey() != null && entry.getValue() != null)
                {
                    headers.set(entry.getKey(), String.valueOf(entry.getValue()));
                }
            }
        }
        if (headers.getFirst(HttpHeaders.CONTENT_TYPE) == null)
        {
            headers.setContentType(MediaType.APPLICATION_JSON);
        }
        return headers;
    }
}
