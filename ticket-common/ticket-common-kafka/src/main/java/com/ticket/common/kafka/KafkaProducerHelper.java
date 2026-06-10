package com.ticket.common.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;

import java.util.function.Consumer;

/**
 * Kafka 消息发送工具类
 * <p>
 * 封装异步发送 + 回调，支持成功/失败处理
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KafkaProducerHelper {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 发送消息（对象自动转JSON）
     */
    public <T> void send(String topic, T message) {
        send(topic, null, message);
    }

    /**
     * 发送消息（指定key，相同key路由到同一分区，保证顺序）
     */
    public <T> void send(String topic, String key, T message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            sendRaw(topic, key, json);
        } catch (JsonProcessingException e) {
            log.error("Kafka消息序列化失败: topic={}, msg={}", topic, message, e);
            throw new RuntimeException("消息序列化失败", e);
        }
    }

    /**
     * 发送原始字符串消息
     */
    public void sendRaw(String topic, String key, String message) {
        ListenableFuture<SendResult<String, String>> future;
        if (key != null) {
            future = kafkaTemplate.send(topic, key, message);
        } else {
            future = kafkaTemplate.send(topic, message);
        }

        future.addCallback(new ListenableFutureCallback<SendResult<String, String>>() {
            @Override
            public void onSuccess(SendResult<String, String> result) {
                log.debug("Kafka发送成功: topic={}, partition={}, offset={}",
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }

            @Override
            public void onFailure(Throwable ex) {
                log.error("Kafka发送失败: topic={}, key={}, msg={}", topic, key, message, ex);
            }
        });
    }

    /**
     * 同步发送（阻塞等待确认，适合关键消息）
     */
    public <T> void sendSync(String topic, T message) throws Exception {
        String json = objectMapper.writeValueAsString(message);
        kafkaTemplate.send(topic, json).get();
    }

    /**
     * 发送消息并自定义成功/失败回调
     */
    public <T> void send(String topic, T message,
                          Consumer<SendResult<String, String>> onSuccess,
                          Consumer<Throwable> onFailure) {
        try {
            String json = objectMapper.writeValueAsString(message);
            kafkaTemplate.send(topic, json).addCallback(
                    new ListenableFutureCallback<SendResult<String, String>>() {
                        @Override
                        public void onSuccess(SendResult<String, String> result) {
                            if (onSuccess != null) onSuccess.accept(result);
                        }

                        @Override
                        public void onFailure(Throwable ex) {
                            if (onFailure != null) onFailure.accept(ex);
                        }
                    }
            );
        } catch (JsonProcessingException e) {
            log.error("Kafka消息序列化失败: topic={}", topic, e);
        }
    }

    /**
     * 发送消息（指定key + 自定义回调）
     */
    public <T> void send(String topic, String key, T message,
                          Consumer<SendResult<String, String>> onSuccess,
                          Consumer<Throwable> onFailure) {
        try {
            String json = objectMapper.writeValueAsString(message);
            ListenableFuture<SendResult<String, String>> future;
            if (key != null) {
                future = kafkaTemplate.send(topic, key, json);
            } else {
                future = kafkaTemplate.send(topic, json);
            }
            future.addCallback(
                    new ListenableFutureCallback<SendResult<String, String>>() {
                        @Override
                        public void onSuccess(SendResult<String, String> result) {
                            if (onSuccess != null) onSuccess.accept(result);
                        }

                        @Override
                        public void onFailure(Throwable ex) {
                            if (onFailure != null) onFailure.accept(ex);
                        }
                    }
            );
        } catch (JsonProcessingException e) {
            log.error("Kafka消息序列化失败: topic={}, key={}", topic, key, e);
        }
    }
}
