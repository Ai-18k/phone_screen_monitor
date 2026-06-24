package com.tongping.server.control;

import java.time.Instant;

public record ControlCommand(
        String commandId,
        String deviceId,
        String type,
        String status,
        Instant createdAt,
        Instant completedAt
) {
}

