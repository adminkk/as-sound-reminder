package com.as.soundreminder.spi;

import com.as.soundreminder.model.request.*;
import com.as.soundreminder.model.response.*;


public interface DeviceClient {

    DevInfoResponse getDevInfo(String imei);

    DevStatusResponse getDevStatus(String imei);

    DevStatusResponse getDevStatus(String imei, String q);

    BaseResponse reboot(String imei);

    BaseResponse startTts(String imei, TtsPlayRequest request);

    WelcomeResponse getWelcome(String imei);

    BaseResponse setWelcome(String imei, SetWelcomeRequest request);

    BaseResponse setAudioVol(String imei, int vol);

    AudioVolResponse getAudioVol(String imei);

    AudioLeftCountResponse audioLeftCount(String imei);

    BaseResponse playUrl(String imei, PlayUrlRequest request);

    BaseResponse startAudio(String imei, StartAudioRequest request);

    BaseResponse downloadAudio(String imei, DownloadAudioRequest request);

    AudioListResponse getAudioList(String imei);

    BaseResponse stopAudio(String imei);

    BaseResponse nextAudio(String imei);

    BaseResponse pauseAudio(String imei, boolean onoff);

    SwitchActionResponse action(String imei, SwitchActionRequest request);

    SwitchActionResponse actions(String imei, SwitchActionsRequest request);

    BaseResponse startDelayTask(String imei, DelayTaskRequest request);

    BaseResponse stopDelayTask(String imei, int slotNum);

    DelayTasksResponse getDelayTasks(String imei);

    TimeTasksResponse getTimeTasks(String imei);

    BaseResponse setTimeTasks(String imei, SetTimeTasksRequest request);

    BaseResponse startOrder(String imei, OrderStartRequest request);

    BaseResponse stopOrder(String imei, int slotNum);

    OrderUpResponse orderUp(String imei, int slotNum);

    MqttParamsResponse getMqtt(String imei);

    BaseResponse setMqtt(String imei, SetMqttRequest request);

    BaseResponse setKeyConfig(String imei, SetKeyConfigRequest request);

    KeyConfigResponse getKeyConfig(String imei);

    BaseResponse setAutoReport(String imei, SetAutoReportRequest request);

    AutoReportResponse getAutoReport(String imei);

    PlayUrlSSLResponse getPlayUrlSSL(String imei);

    BaseResponse setPlayUrlSSL(String imei, SetPlayUrlSSLRequest request);

    boolean isConnected();

    void setEventListener(DeviceEventListener listener);
}
