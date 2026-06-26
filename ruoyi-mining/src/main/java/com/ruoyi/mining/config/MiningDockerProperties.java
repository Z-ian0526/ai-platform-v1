package com.ruoyi.mining.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "mining.deploy.docker")
public class MiningDockerProperties
{
    private boolean enabled = true;
    private String host = "localhost";
    private Integer basePort = 18000;
    private String network = "bridge";
    private Integer deployTimeoutSeconds = 60;

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    public Integer getBasePort() { return basePort; }
    public void setBasePort(Integer basePort) { this.basePort = basePort; }
    public String getNetwork() { return network; }
    public void setNetwork(String network) { this.network = network; }
    public Integer getDeployTimeoutSeconds() { return deployTimeoutSeconds; }
    public void setDeployTimeoutSeconds(Integer deployTimeoutSeconds) { this.deployTimeoutSeconds = deployTimeoutSeconds; }
}
