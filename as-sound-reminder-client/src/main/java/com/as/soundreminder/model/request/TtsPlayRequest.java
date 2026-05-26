package com.as.soundreminder.model.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TtsPlayRequest {
    private String content;
    private Integer vol;
    private Integer repeat;
    private Boolean firstPlay;
}
