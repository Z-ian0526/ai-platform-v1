package com.ruoyi.mining.training.manifest;

import java.util.ArrayList;
import java.util.List;

public class AlgorithmManifest
{
    private String name;
    private String taskType;
    private String framework;
    private String entrypoint;
    private String defaultParamsJson;
    private String runtimeProfile;
    private String baseImage;
    private String pythonVersion;
    private String inferenceConfigJson;
    private final List<String> acceptedFormats = new ArrayList<>();
    private final List<String> modelPatterns = new ArrayList<>();
    private final List<String> metricsPatterns = new ArrayList<>();
    private final List<String> systemPackages = new ArrayList<>();
    private final List<String> smokeImports = new ArrayList<>();

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }
    public String getFramework() { return framework; }
    public void setFramework(String framework) { this.framework = framework; }
    public String getEntrypoint() { return entrypoint; }
    public void setEntrypoint(String entrypoint) { this.entrypoint = entrypoint; }
    public String getDefaultParamsJson() { return defaultParamsJson; }
    public void setDefaultParamsJson(String defaultParamsJson) { this.defaultParamsJson = defaultParamsJson; }
    public String getRuntimeProfile() { return runtimeProfile; }
    public void setRuntimeProfile(String runtimeProfile) { this.runtimeProfile = runtimeProfile; }
    public String getBaseImage() { return baseImage; }
    public void setBaseImage(String baseImage) { this.baseImage = baseImage; }
    public String getPythonVersion() { return pythonVersion; }
    public void setPythonVersion(String pythonVersion) { this.pythonVersion = pythonVersion; }
    public String getInferenceConfigJson() { return inferenceConfigJson; }
    public void setInferenceConfigJson(String inferenceConfigJson) { this.inferenceConfigJson = inferenceConfigJson; }
    public List<String> getAcceptedFormats() { return acceptedFormats; }
    public List<String> getModelPatterns() { return modelPatterns; }
    public List<String> getMetricsPatterns() { return metricsPatterns; }
    public List<String> getSystemPackages() { return systemPackages; }
    public List<String> getSmokeImports() { return smokeImports; }

    public boolean hasManifest()
    {
        return name != null || taskType != null || framework != null || entrypoint != null
                || runtimeProfile != null || baseImage != null || pythonVersion != null || inferenceConfigJson != null
                || !acceptedFormats.isEmpty() || !modelPatterns.isEmpty() || !metricsPatterns.isEmpty()
                || !systemPackages.isEmpty() || !smokeImports.isEmpty();
    }
}


