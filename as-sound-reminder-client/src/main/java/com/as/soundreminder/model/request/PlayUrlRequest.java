package com.as.soundreminder.model.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PlayUrlRequest {
    private String url;
    private Integer vol;
    private Integer repeat;
    private Boolean firstPlay;
    private Boolean useSSL;
}
