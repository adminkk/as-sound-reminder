package com.as.soundreminder.model.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SetKeyConfigRequest {
    private int mode;
    private boolean uploadEnable;
}
