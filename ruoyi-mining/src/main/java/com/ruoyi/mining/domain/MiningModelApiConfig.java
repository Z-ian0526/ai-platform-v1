package com.ruoyi.mining.domain;

import java.util.Date;
import com.ruoyi.common.core.domain.BaseEntity;

public class MiningModelApiConfig extends BaseEntity
{
    private static final long serialVersionUID = 1L;
    private Long id;
    private Long modelId;
    private Long versionId;
    private String serviceBaseUrl;
    private String apiUrl;
    private String method;
    private String authType;
    private String requestTemplate;
    private String responseTemplate;
    private Integer timeoutMs;
    private Integer retryTimes;
    private String status;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getModelId() { return modelId; }
    public void setModelId(Long modelId) { this.modelId = modelId; }
    public Long getVersionId() { return versionId; }
    public void setVersionId(Long versionId) { this.versionId = versionId; }
    public String getServiceBaseUrl() { return serviceBaseUrl; }
    public void setServiceBaseUrl(String serviceBaseUrl) { this.serviceBaseUrl = serviceBaseUrl; }
    public String getApiUrl() { return apiUrl; }
    public void setApiUrl(String apiUrl) { this.apiUrl = apiUrl; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getAuthType() { return authType; }
    public void setAuthType(String authType) { this.authType = authType; }
    public String getRequestTemplate() { return requestTemplate; }
    public void setRequestTemplate(String requestTemplate) { this.requestTemplate = requestTemplate; }
    public String getResponseTemplate() { return responseTemplate; }
    public void setResponseTemplate(String responseTemplate) { this.responseTemplate = responseTemplate; }
    public Integer getTimeoutMs() { return timeoutMs; }
    public void setTimeoutMs(Integer timeoutMs) { this.timeoutMs = timeoutMs; }
    public Integer getRetryTimes() { return retryTimes; }
    public void setRetryTimes(Integer retryTimes) { this.retryTimes = retryTimes; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
