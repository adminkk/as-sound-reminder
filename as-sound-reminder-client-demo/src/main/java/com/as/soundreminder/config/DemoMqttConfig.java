package com.as.soundreminder.config;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@EqualsAndHashCode(callSuper = true)
@Configuration
@ConfigurationProperties(prefix = "mqtt")
@Data
public class DemoMqttConfig extends MqttConfig {

    private String deviceImei;

}
