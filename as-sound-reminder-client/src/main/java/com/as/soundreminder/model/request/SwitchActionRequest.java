package com.as.soundreminder.model.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SwitchActionRequest {
    private int slotNum;
    private String action;
}
