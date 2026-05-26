package com.as.soundreminder.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DevInfoResponse extends BaseResponse {
    private String version;
    private int slotAmount;
    private String model;
    private String mac;
}
