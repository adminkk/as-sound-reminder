package com.as.soundreminder.autoconfigure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.as.soundreminder.config.MqttConfig;
import com.as.soundreminder.mqtt.MqttDeviceClient;
import com.as.soundreminder.mqtt.MqttGateway;
import com.as.soundreminder.spi.DeviceClient;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(MqttClient.class)
@ConditionalOnBean(MqttConfig.class)
public class SoundReminderAutoConfiguration implements DisposableBean {

    private MqttGateway mqttGateway;

    @Bean
    @ConditionalOnMissingBean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    @ConditionalOnMissingBean
    public MqttGateway mqttGateway(MqttConfig config, ObjectMapper objectMapper) throws MqttException {
        MqttGateway gateway = new MqttGateway(config, objectMapper);
        gateway.connect();
        this.mqttGateway = gateway;
        return gateway;
    }

    @Bean
    @ConditionalOnMissingBean
    public DeviceClient deviceClient(MqttGateway mqttGateway, ObjectMapper objectMapper) {
        return new MqttDeviceClient(mqttGateway, objectMapper);
    }

    @Override
    public void destroy() {
        if (mqttGateway != null) {
            mqttGateway.disconnect();
        }
    }
}
