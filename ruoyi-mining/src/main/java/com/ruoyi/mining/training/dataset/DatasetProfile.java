package com.ruoyi.mining.training.dataset;

import java.nio.file.Path;

public class DatasetProfile
{
    private String taskType;
    private String format;
    private boolean trainable;
    private String message;
    private Path configPath;

    public String getTaskType() { return taskType; }
    public void setTaskType(String taskType) { this.taskType = taskType; }
    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }
    public boolean isTrainable() { return trainable; }
    public void setTrainable(boolean trainable) { this.trainable = trainable; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Path getConfigPath() { return configPath; }
    public void setConfigPath(Path configPath) { this.configPath = configPath; }
}
