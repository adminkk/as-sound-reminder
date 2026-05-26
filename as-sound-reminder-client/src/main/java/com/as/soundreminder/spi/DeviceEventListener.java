package com.as.soundreminder.spi;

import com.fasterxml.jackson.databind.JsonNode;

public interface DeviceEventListener {

    void onEvent(String method, JsonNode payload);
}
