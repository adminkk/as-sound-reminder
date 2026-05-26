package com.as.soundreminder.example;

import com.as.soundreminder.model.request.*;
import com.as.soundreminder.model.response.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.as.soundreminder.config.DemoMqttConfig;
import com.as.soundreminder.spi.DeviceClient;
import com.as.soundreminder.spi.DeviceEventListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class DeviceUsageExample implements CommandLineRunner {

    private final DeviceClient deviceClient;
    private final DemoMqttConfig demoMqttConfig;

    public DeviceUsageExample(DeviceClient deviceClient, DemoMqttConfig demoMqttConfig) {
        this.deviceClient = deviceClient;
        this.demoMqttConfig = demoMqttConfig;
    }

    @Override
    public void run(String... args) {
        String imei = demoMqttConfig.getDeviceImei();
        log.info("===== 设备命令调用示例开始 =====");
        log.info("目标设备 IMEI: {}", imei);

        deviceClient.setEventListener(new DemoEventListener());

        // 以下示例按需取消注释执行
        demoGetDevInfo(imei);
        demoTtsPlay(imei);
        demoPlayUrl(imei);
        // demoAudioControl(imei);
        // demoSwitchControl(imei);
        // demoOrderTask(imei);

        log.info("===== 示例代码就绪，等待设备事件... =====");
    }

    private void demoGetDevInfo(String imei) {
        log.info("--- 获取设备信息 ---");
        DevInfoResponse resp = deviceClient.getDevInfo(imei);
        if (resp.isSuccess()) {
            log.info("固件版本: {}", resp.getVersion());
            log.info("设备IMEI: {}", resp.getImei());
            log.info("插槽数量: {}", resp.getSlotAmount());
        }
    }

    private void demoTtsPlay(String imei) {
        log.info("--- TTS 语音播放 ---");
        TtsPlayRequest request = TtsPlayRequest.builder()
                .content("微信收款1000元")
                .vol(100)
                .repeat(1)
                .firstPlay(false)
                .build();
        BaseResponse resp = deviceClient.startTts(imei, request);
        log.info("TTS播放结果: {}", resp.getResult());
    }

    private void demoPlayUrl(String imei) {
        log.info("--- playUrl 语音播放 ---");
        PlayUrlRequest request = PlayUrlRequest.builder()
                .url("https://test.as.cc/coqui-tts?text=%E4%BD%A0%E5%A5%BD%EF%BC%8C%E6%88%91%E6%98%AF%E6%99%93%E6%99%93%E3%80%82")
                .vol(50)
                .repeat(1)
                .firstPlay(false)
                .useSSL(true)
                .build();
        BaseResponse resp = deviceClient.playUrl(imei, request);
        log.info("playUrl播放结果: {}", resp.getResult());
    }

    private void demoAudioControl(String imei) {
        log.info("--- 音频控制 ---");
        BaseResponse volResp = deviceClient.setAudioVol(imei, 70);
        log.info("设置音量结果: {}", volResp.getResult());

        AudioLeftCountResponse countResp = deviceClient.audioLeftCount(imei);
        log.info("剩余待播: {}", countResp.getLeftCount());

        deviceClient.pauseAudio(imei, true);
        deviceClient.pauseAudio(imei, false);
        deviceClient.stopAudio(imei);
    }

    private void demoSwitchControl(String imei) {
        log.info("--- 开关控制 ---");
        SwitchActionRequest onReq = SwitchActionRequest.builder()
                .slotNum(1).action("on").build();
        SwitchActionResponse onResp = deviceClient.action(imei, onReq);
        log.info("打开插槽1结果: {}", onResp.getResult());

        SwitchActionsRequest multiReq = SwitchActionsRequest.builder()
                .slotNums(List.of(1, 2, 3)).action("on").build();
        deviceClient.actions(imei, multiReq);

        DelayTaskRequest delayReq = DelayTaskRequest.builder()
                .slotNum(1).sAction("on").eAction("off").secs(100).build();
        deviceClient.startDelayTask(imei, delayReq);
    }

    private void demoOrderTask(String imei) {
        log.info("--- 订单任务 ---");
        OrderStartRequest startReq = OrderStartRequest.builder()
                .slotNum(1).type("TIME").timeSec(600).maxPower(2000)
                .pullOutStop(false).pullOutStopPower(5)
                .chargeFullStop(false).chargeFullStopPower(10)
                .chargeFullStopSec(60).remark("ORDER_001")
                .build();
        BaseResponse startResp = deviceClient.startOrder(imei, startReq);
        log.info("启动订单结果: {}", startResp.getResult());

        OrderUpResponse orderResp = deviceClient.orderUp(imei, 1);
        log.info("订单状态: {}", orderResp.getResult());

        deviceClient.stopOrder(imei, 1);
    }

    static class DemoEventListener implements DeviceEventListener {
        @Override
        public void onEvent(String method, JsonNode payload) {
            switch (method) {
                case "connected" -> log.info("[事件] 设备上线: imei={}", payload.get("imei").asText());
                case "close" -> log.info("[事件] 设备下线: imei={}", payload.get("imei").asText());
                case "keyPressed" -> log.info("[事件] 按键触发: imei={}", payload.get("imei").asText());
                default -> log.info("[事件] method={}, payload={}", method, payload);
            }
        }
    }
}
