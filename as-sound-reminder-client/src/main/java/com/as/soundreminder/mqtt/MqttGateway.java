package com.as.soundreminder.mqtt;

import com.fasterxml.jackson.databind.JsonNode;
import com.as.soundreminder.config.MqttConfig;
import com.as.soundreminder.spi.DeviceEventListener;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import com.fasterxml.jackson.databind.ObjectMapper;

@Slf4j
public class MqttGateway {

    private final MqttConfig config;
    private final ObjectMapper objectMapper;
    private final ConcurrentHashMap<String, CompletableFuture<JsonNode>> pendingRequests = new ConcurrentHashMap<>();
    private MqttClient client;
    private MqttCallbackHandler callbackHandler;

    public MqttGateway(MqttConfig config, ObjectMapper objectMapper) {
        this.config = config;
        this.objectMapper = objectMapper;
    }

    public void connect() throws MqttException {
        callbackHandler = new MqttCallbackHandler(config, objectMapper, pendingRequests);

        client = new MqttClient(config.getBrokerUrl(), config.getClientId(), new MemoryPersistence());
        callbackHandler.setClient(client);
        client.setCallback(callbackHandler);

        MqttConnectOptions options = buildConnectOptions();
        log.info("正在连接 MQTT Broker: {}", config.getBrokerUrl());
        client.connect(options);
    }

    private MqttConnectOptions buildConnectOptions() {
        MqttConnectOptions options = new MqttConnectOptions();
        options.setCleanSession(config.isCleanSession());
        options.setKeepAliveInterval(config.getKeepAlive());
        options.setAutomaticReconnect(true);
        options.setConnectionTimeout(10);

        if (config.getUsername() != null && !config.getUsername().isEmpty()) {
            options.setUserName(config.getUsername());
            options.setPassword(config.getPassword().toCharArray());
        }

        return options;
    }

    public void publish(String imei, String payload) throws MqttException {
        String topic = config.resolvePublishTopic(imei);
        MqttMessage message = new MqttMessage(payload.getBytes(StandardCharsets.UTF_8));
        message.setQos(config.getDefaultQos());
        client.publish(topic, message);
        log.debug("发送消息到 [{}]: {}", topic, payload);
    }

    public void subscribeDevice(String imei) throws MqttException {
        String topic = config.resolveSubscribeTopic(imei);
        client.subscribe(topic, config.getDefaultQos());
        log.info("订阅设备主题: {}", topic);
    }

    public void registerPending(String frameId, CompletableFuture<JsonNode> future) {
        pendingRequests.put(frameId, future);
    }

    public void removePending(String frameId) {
        pendingRequests.remove(frameId);
    }

    public void setEventListener(DeviceEventListener listener) {
        callbackHandler.setEventListener(listener);
    }

    public boolean isConnected() {
        return client != null && client.isConnected();
    }

    public void disconnect() {
        if (client != null && client.isConnected()) {
            try {
                client.disconnect();
                log.info("MQTT 连接已断开");
            } catch (MqttException e) {
                log.error("断开 MQTT 连接失败", e);
            }
        }
    }

    public long getCommandTimeoutMs() {
        return config.getCommandTimeoutMs();
    }
}
