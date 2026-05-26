# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
# Build all modules (skip tests)
mvn clean install -DskipTests

# Build single module
mvn clean install -pl as-as-sound-reminder-client -DskipTests

# Run tests
mvn test -pl as-sound-reminder-client-demo

# Run the demo application
mvn spring-boot:run -pl as-sound-reminder-client-demo
```

## Architecture

This is a multi-module Maven project providing an MQTT-based SDK for controlling AnSheng (安圣) IoT devices (cloud speakers and smart switches).

**Modules:**

- `as-sound-reminder-client` — The SDK library. Contains the SPI interfaces, request/response models, MQTT transport layer, and Spring Boot auto-configuration. This is what downstream applications depend on.
- `as-sound-reminder-client-demo` — A Spring Boot demo app showing how to integrate the client library.

**Key design:**

- `DeviceClient` (SPI interface) defines all device commands. Each method takes an IMEI string to identify the target device.
- `MqttDeviceClient` implements `DeviceClient` using a request-response pattern over MQTT: sends a command with a `frameId`, then blocks on a `CompletableFuture` until the device replies with the same `frameId` (or timeout).
- `MqttGateway` manages the Paho MQTT connection, topic resolution (publish/subscribe topics use `{imei}` placeholder), and the pending-request registry.
- `MqttCallbackHandler` routes incoming messages: if a `frameId` matches a pending request it completes the future; otherwise it dispatches to `DeviceEventListener` for unsolicited device events (connect/disconnect/keyPress).
- `SoundReminderAutoConfiguration` wires everything up via Spring Boot auto-configuration, conditional on `MqttConfig` bean being present.

**Integration pattern for consumers:**

1. Add `as-sound-reminder-client` dependency
2. Provide a `MqttConfig` bean (or extend it with `@ConfigurationProperties` like `DemoMqttConfig`)
3. Inject `DeviceClient` and call methods

## Conventions

- Java 17, Spring Boot 3.2.x
- Lombok for boilerplate (use `@Data`, `@Builder`, `@Slf4j`)
- Configuration prefix: `mqtt.*` (see `application.yml` in demo)
- All device commands are synchronous (blocking with configurable timeout via `commandTimeoutMs`)
- Request models use builder pattern; response models extend `BaseResponse`
- MQTT topics: publish to `/as/sub/client-{imei}`, subscribe to `/as/pub/#`
