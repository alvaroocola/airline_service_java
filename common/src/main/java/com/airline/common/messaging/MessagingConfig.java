package com.airline.common.messaging;

import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import tools.jackson.databind.ObjectMapper;

/** Solo la activan los servicios que declaran `airline.messaging.enabled=true` (user-service no usa Redis). */
@Configuration
@ConditionalOnProperty(name = "airline.messaging.enabled", havingValue = "true")
public class MessagingConfig {

    @Bean
    RedisMessageListenerContainer redisListenerContainer(RedisConnectionFactory factory) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(factory);
        return container;
    }

    @Bean
    MessageClient messageClient(StringRedisTemplate redis, ObjectMapper mapper,
                                RedisMessageListenerContainer redisListenerContainer) {
        return new RedisMessageClient(redis, mapper, redisListenerContainer);
    }

    @Bean
    RedisMessageServer messageServer(ConfigurableListableBeanFactory beans, StringRedisTemplate redis,
                                     ObjectMapper mapper, RedisMessageListenerContainer redisListenerContainer) {
        return new RedisMessageServer(beans, redis, mapper, redisListenerContainer);
    }
}
