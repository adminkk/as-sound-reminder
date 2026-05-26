package com.as.soundreminder.model.request;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class SetMqttRequest {
    private Map<String, Object> mqttParams;
}
