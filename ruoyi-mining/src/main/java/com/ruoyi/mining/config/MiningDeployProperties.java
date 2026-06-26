package com.ruoyi.mining.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "mining.deploy")
public class MiningDeployProperties
{
    private String mode = "docker";
    private K8s k8s = new K8s();

    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public K8s getK8s() { return k8s; }
    public void setK8s(K8s k8s) { this.k8s = k8s; }

    public static class K8s
    {
        private boolean enabled = false;
        private String namespace = "mining-ai";
        private boolean ingressEnabled = false;

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public String getNamespace() { return namespace; }
        public void setNamespace(String namespace) { this.namespace = namespace; }
        public boolean isIngressEnabled() { return ingressEnabled; }
        public void setIngressEnabled(boolean ingressEnabled) { this.ingressEnabled = ingressEnabled; }
    }
}
