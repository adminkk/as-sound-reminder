package com.as.soundreminder.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DevStatusResponse extends BaseResponse {
    private String netType;
    private int signal;
    private String temperature;
    private JsonNode slots;
}
