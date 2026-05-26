package com.as.soundreminder.model.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class AutoReportResponse extends BaseResponse {
    private int getDevStatusSec;
    private String getDevStatusQ;
    private int orderUpSec;
    private int rs485Sec;
    private int rs485BaudRate;
}
