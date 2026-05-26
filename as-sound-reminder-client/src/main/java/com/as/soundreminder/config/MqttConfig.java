package com.as.soundreminder.config;

import lombok.Data;

@Data
public class MqttConfig {

    private String brokerUrl;
    private String clientId;
    private String username;
    private String password;
    private String publishTopic;
    private String subscribeTopic;
    private int defaultQos = 1;
    private int keepAlive = 30;
    private boolean cleanSession = true;
    private long reconnectDelayMs = 5000;
    private long commandTimeoutMs = 10000;


    public String resolvePublishTopic(String imei) {
        return publishTopic.replace("{imei}", imei);
    }

    public String resolveSubscribeTopic(String imei) {
        return subscribeTopic.replace("{imei}", imei);
    }


}
