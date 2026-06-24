package com.tongping.server.session;

import java.time.Instant;

public record CastSession(
        String sessionId,
        String deviceId,
        String roomName,
        String status,
        Instant startedAt,
        Instant endedAt
) {
}
