package com.as.soundreminder.model.request;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class SetTimeTasksRequest {
    private List<Map<String, Object>> tasks;
}
