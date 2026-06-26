package com.ruoyi.mining.domain;

import java.util.Date;

public class MiningModelIoTemplate
{
    private Long id;
    private Long modelId;
    private Long versionId;
    private String inputSchema;
    private String outputSchema;
    private String exampleRequest;
    private String exampleResponse;
    private Date createdTime;
    private Date updatedTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getModelId() { return modelId; }
    public void setModelId(Long modelId) { this.modelId = modelId; }
    public Long getVersionId() { return versionId; }
    public void setVersionId(Long versionId) { this.versionId = versionId; }
    public String getInputSchema() { return inputSchema; }
    public void setInputSchema(String inputSchema) { this.inputSchema = inputSchema; }
    public String getOutputSchema() { return outputSchema; }
    public void setOutputSchema(String outputSchema) { this.outputSchema = outputSchema; }
    public String getExampleRequest() { return exampleRequest; }
    public void setExampleRequest(String exampleRequest) { this.exampleRequest = exampleRequest; }
    public String getExampleResponse() { return exampleResponse; }
    public void setExampleResponse(String exampleResponse) { this.exampleResponse = exampleResponse; }
    public Date getCreatedTime() { return createdTime; }
    public void setCreatedTime(Date createdTime) { this.createdTime = createdTime; }
    public Date getUpdatedTime() { return updatedTime; }
    public void setUpdatedTime(Date updatedTime) { this.updatedTime = updatedTime; }
}
