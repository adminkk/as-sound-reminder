package com.as.soundreminder.mqtt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.as.soundreminder.config.MqttConfig;
import com.as.soundreminder.spi.DeviceEventListener;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public class MqttCallbackHandler implements MqttCallbackExtended {

    private final MqttConfig config;
    private final ObjectMapper objectMapper;
    private final ConcurrentHashMap<String, CompletableFuture<JsonNode>> pendingRequests;
    private DeviceEventListener eventListener;
    private MqttClient client;

    public MqttCallbackHandler(MqttConfig config, ObjectMapper objectMapper,
                               ConcurrentHashMap<String, CompletableFuture<JsonNode>> pendingRequests) {
        this.config = config;
        this.objectMapper = objectMapper;
        this.pendingRequests = pendingRequests;
    }

    public void setEventListener(DeviceEventListener eventListener) {
        this.eventListener = eventListener;
    }

    public void setClient(MqttClient client) {
        this.client = client;
    }

    @Override
    public void connectComplete(boolean reconnect, String serverURI) {
        log.info("MQTT 连接{}成功: {}", reconnect ? "重新" : "", serverURI);
        try {
            String topic = config.resolveSubscribeTopic("+");
            client.subscribe(topic, config.getDefaultQos());
            log.info("已订阅主题: {}", topic);
        } catch (MqttException e) {
            log.error("订阅主题失败", e);
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        log.warn("MQTT 连接断开: {}，将自动重连...", cause.getMessage());
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) {
        String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
        log.debug("收到消息 [{}]: {}", topic, payload);
        try {
            JsonNode json = objectMapper.readTree(payload);
            String frameId = json.has("frameId") ? json.get("frameId").asText() : "";

            if (!frameId.isEmpty()) {
                CompletableFuture<JsonNode> future = pendingRequests.remove(frameId);
                if (future != null) {
                    future.complete(json);
                    return;
                }
            }

            if (eventListener != null) {
                String method = json.has("method") ? json.get("method").asText() : "";
                eventListener.onEvent(method, json);
            }
        } catch (Exception e) {
            log.error("解析消息失败: {}", payload, e);
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
    }
}
