package com.ruoyi.mining.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.mining.constants.MiningConstants;
import com.ruoyi.mining.domain.MiningModel;
import com.ruoyi.mining.domain.MiningModelImage;
import com.ruoyi.mining.service.IMiningModelImageService;

@Service
public class K8sModelDeployService
{
    @Autowired
    private IMiningModelImageService imageService;

    public Map<String, Object> generateManifests(MiningModel model, K8sDeployOptions options)
    {
        MiningModelImage image = findReadyImage(model.getId());
        String appName = "mining-model-" + model.getId();
        String namespace = defaultValue(options.getNamespace(), "mining");
        String version = defaultValue(model.getVersionNo(), String.valueOf(model.getCurrentVersionId()));
        String servicePort = String.valueOf(image.getPort() != null ? image.getPort() : 8000);
        String imageName = trimSlash(image.getRegistry()) + "/" + trimSlash(image.getProject())
                + "/" + image.getImageName() + ":" + image.getTag();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("deploymentYaml", deploymentYaml(appName, namespace, imageName, servicePort, options));
        result.put("serviceYaml", serviceYaml(appName, namespace, servicePort));
        result.put("ingressYaml", ingressYaml(appName, namespace, model.getId(), version, servicePort, options));
        result.put("gatewayPath", "/model-api/" + model.getId() + "/" + version + "/predict");
        result.put("mode", "k8s-manifest-only");
        return result;
    }

    private MiningModelImage findReadyImage(Long modelId)
    {
        List<MiningModelImage> images = imageService.selectMiningModelImageByModelId(modelId);
        for (MiningModelImage image : images)
        {
            if (MiningConstants.IMAGE_STATUS_IMAGE_READY.equals(image.getStatus()))
            {
                return image;
            }
        }
        throw new ServiceException("No IMAGE_READY image registered for model " + modelId);
    }

    private String deploymentYaml(String appName, String namespace, String imageName, String servicePort,
            K8sDeployOptions options)
    {
        return "apiVersion: apps/v1\n"
                + "kind: Deployment\n"
                + "metadata:\n"
                + "  name: " + appName + "\n"
                + "  namespace: " + namespace + "\n"
                + "spec:\n"
                + "  replicas: " + options.getReplicasOrDefault() + "\n"
                + "  selector:\n"
                + "    matchLabels:\n"
                + "      app: " + appName + "\n"
                + "  template:\n"
                + "    metadata:\n"
                + "      labels:\n"
                + "        app: " + appName + "\n"
                + "    spec:\n"
                + "      containers:\n"
                + "        - name: model\n"
                + "          image: " + imageName + "\n"
                + "          ports:\n"
                + "            - containerPort: " + servicePort + "\n"
                + "          resources:\n"
                + "            requests:\n"
                + "              cpu: " + defaultValue(options.getCpuRequest(), "250m") + "\n"
                + "              memory: " + defaultValue(options.getMemoryRequest(), "512Mi") + "\n"
                + "            limits:\n"
                + "              cpu: " + defaultValue(options.getCpuLimit(), "1000m") + "\n"
                + "              memory: " + defaultValue(options.getMemoryLimit(), "1Gi") + "\n";
    }

    private String serviceYaml(String appName, String namespace, String servicePort)
    {
        return "apiVersion: v1\n"
                + "kind: Service\n"
                + "metadata:\n"
                + "  name: " + appName + "\n"
                + "  namespace: " + namespace + "\n"
                + "spec:\n"
                + "  selector:\n"
                + "    app: " + appName + "\n"
                + "  ports:\n"
                + "    - port: " + servicePort + "\n"
                + "      targetPort: " + servicePort + "\n";
    }

    private String ingressYaml(String appName, String namespace, Long modelId, String version, String servicePort,
            K8sDeployOptions options)
    {
        return "apiVersion: networking.k8s.io/v1\n"
                + "kind: Ingress\n"
                + "metadata:\n"
                + "  name: " + appName + "\n"
                + "  namespace: " + namespace + "\n"
                + "spec:\n"
                + "  rules:\n"
                + "    - host: " + defaultValue(options.getHost(), "localhost") + "\n"
                + "      http:\n"
                + "        paths:\n"
                + "          - path: /model-api/" + modelId + "/" + version + "\n"
                + "            pathType: Prefix\n"
                + "            backend:\n"
                + "              service:\n"
                + "                name: " + appName + "\n"
                + "                port:\n"
                + "                  number: " + servicePort + "\n";
    }

    private String defaultValue(String value, String defaultValue)
    {
        return value == null || value.isEmpty() ? defaultValue : value;
    }

    private String trimSlash(String value)
    {
        return value == null ? "" : value.replaceAll("^/+", "").replaceAll("/+$", "");
    }

    public static class K8sDeployOptions
    {
        private String namespace;
        private String host;
        private Integer replicas;
        private String cpuRequest;
        private String cpuLimit;
        private String memoryRequest;
        private String memoryLimit;

        public String getNamespace() { return namespace; }
        public void setNamespace(String namespace) { this.namespace = namespace; }
        public String getHost() { return host; }
        public void setHost(String host) { this.host = host; }
        public Integer getReplicas() { return replicas; }
        public void setReplicas(Integer replicas) { this.replicas = replicas; }
        public int getReplicasOrDefault() { return replicas == null || replicas < 1 ? 1 : replicas; }
        public String getCpuRequest() { return cpuRequest; }
        public void setCpuRequest(String cpuRequest) { this.cpuRequest = cpuRequest; }
        public String getCpuLimit() { return cpuLimit; }
        public void setCpuLimit(String cpuLimit) { this.cpuLimit = cpuLimit; }
        public String getMemoryRequest() { return memoryRequest; }
        public void setMemoryRequest(String memoryRequest) { this.memoryRequest = memoryRequest; }
        public String getMemoryLimit() { return memoryLimit; }
        public void setMemoryLimit(String memoryLimit) { this.memoryLimit = memoryLimit; }
    }
}
