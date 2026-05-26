package com.as.soundreminder.model.request;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SwitchActionsRequest {
    private List<Integer> slotNums;
    private String action;
}
