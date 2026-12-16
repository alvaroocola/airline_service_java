package com.airline.common.messaging;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Cuando todos los beans están creados, busca por reflexión los métodos con @MessagePattern y suscribe
 * cada uno a su canal. El parámetro del método se construye desde `data` con Jackson.
 */
public class RedisMessageServer implements SmartInitializingSingleton {

    private static final Logger log = LoggerFactory.getLogger(RedisMessageServer.class);

    private final ConfigurableListableBeanFactory beans;
    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;
    private final RedisMessageListenerContainer container;

    public RedisMessageServer(ConfigurableListableBeanFactory beans, StringRedisTemplate redis,
                              ObjectMapper mapper, RedisMessageListenerContainer container) {
        this.beans = beans;
        this.redis = redis;
        this.mapper = mapper;
        this.container = container;
    }

    @Override
    public void afterSingletonsInstantiated() {
        for (String name : beans.getBeanDefinitionNames()) {
            Class<?> type = beans.getType(name);
            if (type == null || !type.getName().startsWith("com.airline")) {
                continue;
            }
            Object bean = beans.getBean(name);
            for (Method method : AopUtils.getTargetClass(bean).getDeclaredMethods()) {
                MessagePattern pattern = method.getAnnotation(MessagePattern.class);
                if (pattern != null) {
                    subscribe(pattern.value(), bean, method);
                }
            }
        }
    }

    private void subscribe(String pattern, Object bean, Method method) {
        // getMethod sobre la clase del bean (puede ser un proxy) para que @Transactional siga actuando.
        Method invocable = AopUtils.selectInvocableMethod(method, bean.getClass());
        invocable.setAccessible(true);
        container.addMessageListener((message, ignored) ->
                handle(pattern, bean, invocable, new String(message.getBody(), StandardCharsets.UTF_8)),
                new ChannelTopic(pattern));
        log.info("Listening to message '{}'", pattern);
    }

    private void handle(String pattern, Object bean, Method method, String raw) {
        JsonNode request = mapper.readTree(raw);
        Map<String, Object> reply = new LinkedHashMap<>();
        reply.put("id", request.path("id").asString(""));
        try {
            Object argument = mapper.treeToValue(request.path("data"), method.getParameterTypes()[0]);
            reply.put("response", method.invoke(bean, argument));
        } catch (InvocationTargetException exception) {
            log.error("Message '{}' failed", pattern, exception.getCause());
            reply.put("err", "Internal server error");
        } catch (ReflectiveOperationException | RuntimeException exception) {
            log.error("Message '{}' could not be handled", pattern, exception);
            reply.put("err", "Internal server error");
        }
        reply.put("isDisposed", true);
        redis.convertAndSend(pattern + ".reply", mapper.writeValueAsString(reply));
    }
}
