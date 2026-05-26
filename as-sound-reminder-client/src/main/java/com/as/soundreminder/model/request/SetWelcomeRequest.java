package com.as.soundreminder.model.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SetWelcomeRequest {
    private String content;
    private boolean enabled;
}
