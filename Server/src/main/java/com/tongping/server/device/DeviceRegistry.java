package com.tongping.server.device;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DeviceRegistry {
    private final Map<String, DeviceState> devices = new ConcurrentHashMap<>();

    public DeviceState register(String androidId, String deviceName) {
        String deviceId = androidId == null || androidId.isBlank() ? UUID.randomUUID().toString() : androidId;
        DeviceState state = new DeviceState(deviceId, deviceName, "ONLINE", Instant.now());
        devices.put(deviceId, state);
        return state;
    }

    public DeviceState heartbeat(String deviceId) {
        DeviceState existing = devices.get(deviceId);
        DeviceState updated = new DeviceState(deviceId, existing == null ? deviceId : existing.deviceName(), "ONLINE", Instant.now());
        devices.put(deviceId, updated);
        return updated;
    }

    public Collection<DeviceState> all() {
        return devices.values();
    }
}

