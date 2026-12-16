package com.airline.common.messaging;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Mismo protocolo que el transporte Redis de NestJS: se publica {pattern,data,id} en el canal `pattern`
 * y la respuesta llega a `pattern.reply` como {id,response}. Así estos servicios podrían convivir con los originales.
 */
public class RedisMessageClient implements MessageClient {

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;
    /** Peticiones en vuelo, por id. Varios hilos a la vez: ConcurrentHashMap. */
    private final Map<String, CompletableFuture<JsonNode>> pending = new ConcurrentHashMap<>();

    public RedisMessageClient(StringRedisTemplate redis, ObjectMapper mapper,
                              RedisMessageListenerContainer container) {
        this.redis = redis;
        this.mapper = mapper;
        container.addMessageListener((message, pattern) -> onReply(message), new PatternTopic("*.reply"));
    }

    @Override
    public JsonNode send(String pattern, Object data, Duration timeout) {
        String id = UUID.randomUUID().toString();
        CompletableFuture<JsonNode> reply = new CompletableFuture<>();
        pending.put(id, reply);
        try {
            String body = mapper.writeValueAsString(Map.of("pattern", pattern, "data", data, "id", id));
            Long receivers = redis.convertAndSend(pattern, body);
            if (receivers != null && receivers == 0) {
                throw new MessagingException("No service is listening to " + pattern);
            }
            return reply.get(timeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException exception) {
            throw new MessagingException("Timeout waiting for " + pattern, exception);
        } catch (ExecutionException exception) {
            throw new MessagingException("Error replied by " + pattern, exception.getCause());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new MessagingException("Interrupted waiting for " + pattern, exception);
        } catch (MessagingException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new MessagingException("Could not send " + pattern, exception);
        } finally {
            pending.remove(id);
        }
    }

    private void onReply(Message message) {
        JsonNode body = mapper.readTree(new String(message.getBody(), StandardCharsets.UTF_8));
        CompletableFuture<JsonNode> reply = pending.get(body.path("id").asString(""));
        if (reply == null) {
            return;
        }
        if (body.hasNonNull("err")) {
            reply.completeExceptionally(new MessagingException(body.get("err").toString()));
        } else {
            reply.complete(body.path("response"));
        }
    }
}
