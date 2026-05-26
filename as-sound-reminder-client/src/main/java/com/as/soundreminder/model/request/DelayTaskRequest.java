package com.as.soundreminder.model.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DelayTaskRequest {
    private int slotNum;
    private String sAction;
    private String eAction;
    private int secs;
}
