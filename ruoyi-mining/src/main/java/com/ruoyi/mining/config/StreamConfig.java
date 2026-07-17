package com.ruoyi.mining.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.stream.ReadOffset;
import org.springframework.data.redis.core.StreamOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import com.ruoyi.mining.constants.MiningConstants;

import jakarta.annotation.PostConstruct;
import java.util.concurrent.Executor;

@Configuration
@EnableScheduling
@EnableAsync
public class StreamConfig
{
    private static final Logger log = LoggerFactory.getLogger(StreamConfig.class);

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Bean
    public StreamOperations<String, Object, Object> streamOperations()
    {
        return stringRedisTemplate.opsForStream();
    }

    @Bean("modelDeployExecutor")
    public Executor modelDeployExecutor()
    {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(20);
        executor.setThreadNamePrefix("model-deploy-");
        executor.initialize();
        return executor;
    }

    @PostConstruct
    public void initStreamGroup()
    {
        try
        {
            if (stringRedisTemplate == null)
            {
                log.warn("StringRedisTemplate not available, skipping stream init");
                return;
            }

            String key = MiningConstants.STREAM_KEY;
            String group = MiningConstants.STREAM_GROUP;

            // Create consumer group if not exists
            boolean exists = false;
            try
            {
                var groups = stringRedisTemplate.opsForStream().groups(key);
                exists = groups.stream().anyMatch(g -> g.groupName().equals(group));
            }
            catch (Exception e)
            {
                log.debug("Error checking groups (stream may not exist yet): {}", e.getMessage());
            }

            if (!exists)
            {
                try
                {
                    stringRedisTemplate.opsForStream().createGroup(key, group);
                    log.info("Created consumer group '{}' for stream '{}'", group, key);
                }
                catch (Exception e)
                {
                    if (e.getMessage() != null && e.getMessage().contains("BUSYGROUP"))
                    {
                        log.info("Consumer group '{}' already exists", group);
                    }
                    else
                    {
                        log.warn("Could not create consumer group: {}", e.getMessage());
                    }
                }
            }
            else
            {
                log.info("Consumer group '{}' already exists", group);
            }
        }
        catch (Exception e)
        {
            log.warn("Stream initialization skipped: {}", e.getMessage());
        }
    }
}
