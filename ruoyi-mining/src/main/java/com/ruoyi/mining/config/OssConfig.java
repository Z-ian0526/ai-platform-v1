package com.ruoyi.mining.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.ruoyi.mining.service.IOssService;
import com.ruoyi.mining.service.impl.LocalOssService;
import com.ruoyi.mining.service.impl.MinioOssService;

@Configuration
@EnableConfigurationProperties(StorageProperties.class)
public class OssConfig
{
    private static final Logger log = LoggerFactory.getLogger(OssConfig.class);

    @Bean
    @ConditionalOnMissingBean(IOssService.class)
    public IOssService ossService(StorageProperties properties)
    {
        if (properties.isMinioAvailable())
        {
            log.info("Initializing MinIO OSS service (endpoint: {}, bucket: {})",
                    properties.getEndpoint(), properties.getBucket());
            return new MinioOssService(properties);
        }
        log.info("MinIO not configured. Using local filesystem storage.");
        return new LocalOssService(properties);
    }
}
