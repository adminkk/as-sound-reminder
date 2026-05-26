package com.as.soundreminder.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class BaseResponse {
    private String method;
    private String frameId;
    private String result;
    private String imei;
    private long timestamp;

    public boolean isSuccess() {
        return "ok".equals(result);
    }
}
