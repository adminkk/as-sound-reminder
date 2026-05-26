package com.as.soundreminder.model.request;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@Builder
public class DownloadAudioRequest {
    private List<AudioTask> tasks;

    @Data
    @Builder
    public static class AudioTask {
        private String name;
        private String url;
    }
}
