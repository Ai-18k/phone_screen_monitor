package com.tongping.server.device;

import java.time.Instant;

public record DeviceState(
        String deviceId,
        String deviceName,
        String status,
        Instant lastSeenAt
) {
}

