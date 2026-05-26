package com.as.soundreminder.mqtt;

import com.as.soundreminder.model.request.*;
import com.as.soundreminder.model.response.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.as.soundreminder.spi.DeviceClient;
import com.as.soundreminder.spi.DeviceEventListener;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
public class MqttDeviceClient implements DeviceClient {

    private final MqttGateway mqttGateway;
    private final ObjectMapper objectMapper;

    public MqttDeviceClient(MqttGateway mqttGateway, ObjectMapper objectMapper) {
        this.mqttGateway = mqttGateway;
        this.objectMapper = objectMapper;
    }

    @Override
    public DevInfoResponse getDevInfo(String imei) {
        return sendAndWait(imei, baseCommand("getDevInfo"), DevInfoResponse.class);
    }

    @Override
    public DevStatusResponse getDevStatus(String imei) {
        return sendAndWait(imei, baseCommand("getDevStatus"), DevStatusResponse.class);
    }

    @Override
    public DevStatusResponse getDevStatus(String imei, String q) {
        Map<String, Object> cmd = baseCommand("getDevStatus");
        if (q != null && !q.isEmpty()) cmd.put("q", q);
        return sendAndWait(imei, cmd, DevStatusResponse.class);
    }

    @Override
    public BaseResponse reboot(String imei) {
        return sendAndWait(imei, baseCommand("reboot"), BaseResponse.class);
    }

    @Override
    public BaseResponse startTts(String imei, TtsPlayRequest request) {
        Map<String, Object> cmd = baseCommand("startTts");
        cmd.put("content", request.getContent());
        if (request.getVol() != null) cmd.put("vol", request.getVol());
        if (request.getRepeat() != null) cmd.put("repeat", request.getRepeat());
        if (request.getFirstPlay() != null) cmd.put("firstPlay", request.getFirstPlay());
        return sendAndWait(imei, cmd, BaseResponse.class);
    }

    @Override
    public WelcomeResponse getWelcome(String imei) {
        return sendAndWait(imei, baseCommand("getWelcome"), WelcomeResponse.class);
    }

    @Override
    public BaseResponse setWelcome(String imei, SetWelcomeRequest request) {
        Map<String, Object> cmd = baseCommand("setWelcome");
        cmd.put("content", request.getContent());
        cmd.put("enabled", request.isEnabled());
        return sendAndWait(imei, cmd, BaseResponse.class);
    }

    @Override
    public BaseResponse setAudioVol(String imei, int vol) {
        Map<String, Object> cmd = baseCommand("setAudioVol");
        cmd.put("vol", vol);
        return sendAndWait(imei, cmd, BaseResponse.class);
    }

    @Override
    public AudioVolResponse getAudioVol(String imei) {
        return sendAndWait(imei, baseCommand("getAudioVol"), AudioVolResponse.class);
    }

    @Override
    public AudioLeftCountResponse audioLeftCount(String imei) {
        return sendAndWait(imei, baseCommand("audioLeftCount"), AudioLeftCountResponse.class);
    }

    @Override
    public BaseResponse playUrl(String imei, PlayUrlRequest request) {
        Map<String, Object> cmd = baseCommand("playUrl");
        cmd.put("url", request.getUrl());
        if (request.getVol() != null) cmd.put("vol", request.getVol());
        if (request.getRepeat() != null) cmd.put("repeat", request.getRepeat());
        if (request.getFirstPlay() != null) cmd.put("firstPlay", request.getFirstPlay());
        if (request.getUseSSL() != null) cmd.put("useSSL", request.getUseSSL());
        return sendAndWait(imei, cmd, BaseResponse.class);
    }

    @Override
    public BaseResponse startAudio(String imei, StartAudioRequest request) {
        Map<String, Object> cmd = baseCommand("startAudio");
        cmd.put("name", request.getName());
        if (request.getVol() != null) cmd.put("vol", request.getVol());
        if (request.getRepeat() != null) cmd.put("repeat", request.getRepeat());
        if (request.getFirstPlay() != null) cmd.put("firstPlay", request.getFirstPlay());
        return sendAndWait(imei, cmd, BaseResponse.class);
    }

    @Override
    public BaseResponse downloadAudio(String imei, DownloadAudioRequest request) {
        Map<String, Object> cmd = baseCommand("downloadAudio");
        List<Map<String, String>> tasks = new ArrayList<>();
        for (DownloadAudioRequest.AudioTask task : request.getTasks()) {
            Map<String, String> t = new HashMap<>();
            t.put("name", task.getName());
            t.put("url", task.getUrl());
            tasks.add(t);
        }
        cmd.put("tasks", tasks);
        return sendAndWait(imei, cmd, BaseResponse.class);
    }

    @Override
    public AudioListResponse getAudioList(String imei) {
        return sendAndWait(imei, baseCommand("getAudioList"), AudioListResponse.class);
    }

    @Override
    public BaseResponse stopAudio(String imei) {
        return sendAndWait(imei, baseCommand("stopAudio"), BaseResponse.class);
    }

    @Override
    public BaseResponse nextAudio(String imei) {
        return sendAndWait(imei, baseCommand("nextAudio"), BaseResponse.class);
    }

    @Override
    public BaseResponse pauseAudio(String imei, boolean onoff) {
        Map<String, Object> cmd = baseCommand("pauseAudio");
        cmd.put("onoff", onoff);
        return sendAndWait(imei, cmd, BaseResponse.class);
    }

    @Override
    public SwitchActionResponse action(String imei, SwitchActionRequest request) {
        Map<String, Object> cmd = baseCommand("action");
        cmd.put("slotNum", request.getSlotNum());
        cmd.put("action", request.getAction());
        return sendAndWait(imei, cmd, SwitchActionResponse.class);
    }

    @Override
    public SwitchActionResponse actions(String imei, SwitchActionsRequest request) {
        Map<String, Object> cmd = baseCommand("actions");
        cmd.put("slotNums", request.getSlotNums());
        cmd.put("action", request.getAction());
        return sendAndWait(imei, cmd, SwitchActionResponse.class);
    }

    @Override
    public BaseResponse startDelayTask(String imei, DelayTaskRequest request) {
        Map<String, Object> cmd = baseCommand("startDelayTask");
        cmd.put("slotNum", request.getSlotNum());
        cmd.put("enable", true);
        cmd.put("sAction", request.getSAction());
        cmd.put("eAction", request.getEAction());
        cmd.put("secs", request.getSecs());
        return sendAndWait(imei, cmd, BaseResponse.class);
    }

    @Override
    public BaseResponse stopDelayTask(String imei, int slotNum) {
        Map<String, Object> cmd = baseCommand("stopDelayTask");
        cmd.put("slotNum", slotNum);
        return sendAndWait(imei, cmd, BaseResponse.class);
    }

    @Override
    public DelayTasksResponse getDelayTasks(String imei) {
        return sendAndWait(imei, baseCommand("getDelayTasks"), DelayTasksResponse.class);
    }

    @Override
    public TimeTasksResponse getTimeTasks(String imei) {
        return sendAndWait(imei, baseCommand("getTimeTasks"), TimeTasksResponse.class);
    }

    @Override
    public BaseResponse setTimeTasks(String imei, SetTimeTasksRequest request) {
        Map<String, Object> cmd = baseCommand("setTimeTasks");
        cmd.put("tasks", request.getTasks());
        return sendAndWait(imei, cmd, BaseResponse.class);
    }

    @Override
    public BaseResponse startOrder(String imei, OrderStartRequest request) {
        Map<String, Object> cmd = baseCommand("start");
        cmd.put("slotNum", request.getSlotNum());
        cmd.put("type", request.getType());
        if (request.getTimeSec() != null) cmd.put("timeSec", request.getTimeSec());
        if (request.getPowerKwh() != null) cmd.put("powerKwh", request.getPowerKwh());
        if (request.getPowerMaxSec() != null) cmd.put("powerMaxSec", request.getPowerMaxSec());
        cmd.put("maxPower", request.getMaxPower());
        cmd.put("pullOutStop", request.isPullOutStop());
        cmd.put("pullOutStopPower", request.getPullOutStopPower());
        cmd.put("chargeFullStop", request.isChargeFullStop());
        cmd.put("chargeFullStopPower", request.getChargeFullStopPower());
        cmd.put("chargeFullStopSec", request.getChargeFullStopSec());
        if (request.getRemark() != null) cmd.put("remark", request.getRemark());
        return sendAndWait(imei, cmd, BaseResponse.class);
    }

    @Override
    public BaseResponse stopOrder(String imei, int slotNum) {
        Map<String, Object> cmd = baseCommand("stop");
        cmd.put("slotNum", slotNum);
        return sendAndWait(imei, cmd, BaseResponse.class);
    }

    @Override
    public OrderUpResponse orderUp(String imei, int slotNum) {
        Map<String, Object> cmd = baseCommand("orderUp");
        cmd.put("slotNum", slotNum);
        return sendAndWait(imei, cmd, OrderUpResponse.class);
    }

    @Override
    public MqttParamsResponse getMqtt(String imei) {
        return sendAndWait(imei, baseCommand("getMqtt"), MqttParamsResponse.class);
    }

    @Override
    public BaseResponse setMqtt(String imei, SetMqttRequest request) {
        Map<String, Object> cmd = baseCommand("setMqtt");
        cmd.put("mqttParams", request.getMqttParams());
        return sendAndWait(imei, cmd, BaseResponse.class);
    }

    @Override
    public BaseResponse setKeyConfig(String imei, SetKeyConfigRequest request) {
        Map<String, Object> cmd = baseCommand("setKeyConfig");
        cmd.put("mode", request.getMode());
        cmd.put("uploadEnable", request.isUploadEnable());
        return sendAndWait(imei, cmd, BaseResponse.class);
    }

    @Override
    public KeyConfigResponse getKeyConfig(String imei) {
        return sendAndWait(imei, baseCommand("getKeyConfig"), KeyConfigResponse.class);
    }

    @Override
    public BaseResponse setAutoReport(String imei, SetAutoReportRequest request) {
        Map<String, Object> cmd = baseCommand("setAutoReport");
        cmd.put("getDevStatusSec", request.getGetDevStatusSec());
        if (request.getGetDevStatusQ() != null) cmd.put("getDevStatusQ", request.getGetDevStatusQ());
        cmd.put("orderUpSec", request.getOrderUpSec());
        cmd.put("rs485Sec", request.getRs485Sec());
        cmd.put("rs485BaudRate", request.getRs485BaudRate());
        return sendAndWait(imei, cmd, BaseResponse.class);
    }

    @Override
    public AutoReportResponse getAutoReport(String imei) {
        return sendAndWait(imei, baseCommand("getAutoReport"), AutoReportResponse.class);
    }

    @Override
    public PlayUrlSSLResponse getPlayUrlSSL(String imei) {
        return sendAndWait(imei, baseCommand("getPlayUrlSSL"), PlayUrlSSLResponse.class);
    }

    @Override
    public BaseResponse setPlayUrlSSL(String imei, SetPlayUrlSSLRequest request) {
        Map<String, Object> cmd = baseCommand("setPlayUrlSSL");
        if (request.getCaCert() != null) cmd.put("caCert", request.getCaCert());
        if (request.getClientCert() != null) cmd.put("clientCert", request.getClientCert());
        if (request.getPrivateKey() != null) cmd.put("privateKey", request.getPrivateKey());
        return sendAndWait(imei, cmd, BaseResponse.class);
    }

    @Override
    public boolean isConnected() {
        return mqttGateway.isConnected();
    }

    @Override
    public void setEventListener(DeviceEventListener listener) {
        mqttGateway.setEventListener(listener);
    }

    // ==================== Private helpers ====================

    private static String generateFrameId() {
        return String.valueOf(System.currentTimeMillis());
    }

    private Map<String, Object> baseCommand(String method) {
        Map<String, Object> cmd = new HashMap<>();
        cmd.put("method", method);
        cmd.put("frameId", generateFrameId());
        return cmd;
    }

    private <T> T sendAndWait(String imei, Map<String, Object> command, Class<T> responseType) {
        String frameId = (String) command.get("frameId");
        CompletableFuture<JsonNode> future = new CompletableFuture<>();
        mqttGateway.registerPending(frameId, future);

        try {
            String payload = objectMapper.writeValueAsString(command);
            mqttGateway.publish(imei, payload);
            JsonNode response = future.get(mqttGateway.getCommandTimeoutMs(), TimeUnit.MILLISECONDS);
            return objectMapper.treeToValue(response, responseType);
        } catch (TimeoutException e) {
            mqttGateway.removePending(frameId);
            log.warn("命令应答超时: imei={}, method={}, frameId={}", imei, command.get("method"), frameId);
            throw new RuntimeException("命令应答超时", e);
        } catch (Exception e) {
            mqttGateway.removePending(frameId);
            log.error("命令执行异常: imei={}, method={}", imei, command.get("method"), e);
            throw new RuntimeException("命令执行异常", e);
        }
    }
}
