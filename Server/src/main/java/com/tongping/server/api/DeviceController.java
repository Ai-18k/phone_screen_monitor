package com.tongping.server.api;

import com.tongping.server.device.DeviceRegistry;
import com.tongping.server.device.DeviceState;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {
    private final DeviceRegistry deviceRegistry;

    public DeviceController(DeviceRegistry deviceRegistry) {
        this.deviceRegistry = deviceRegistry;
    }

    @PostMapping("/register")
    DeviceState register(@Valid @RequestBody RegisterDeviceRequest request) {
        return deviceRegistry.register(request.androidId(), request.deviceName());
    }

    @PostMapping("/heartbeat")
    DeviceState heartbeat(@Valid @RequestBody HeartbeatRequest request) {
        return deviceRegistry.heartbeat(request.deviceId());
    }

    @GetMapping
    Collection<DeviceState> devices() {
        return deviceRegistry.all();
    }

    public record RegisterDeviceRequest(String androidId, @NotBlank String deviceName) {
    }

    public record HeartbeatRequest(@NotBlank String deviceId) {
    }
}

