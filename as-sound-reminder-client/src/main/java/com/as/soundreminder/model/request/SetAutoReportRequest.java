package com.as.soundreminder.model.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SetAutoReportRequest {
    private int getDevStatusSec;
    private String getDevStatusQ;
    private int orderUpSec;
    private int rs485Sec;
    private int rs485BaudRate;
}
