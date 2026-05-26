package com.as.soundreminder.model.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderStartRequest {
    private int slotNum;
    private String type;
    private Integer timeSec;
    private Double powerKwh;
    private Integer powerMaxSec;
    private int maxPower;
    private boolean pullOutStop;
    private int pullOutStopPower;
    private boolean chargeFullStop;
    private int chargeFullStopPower;
    private int chargeFullStopSec;
    private String remark;
}
