package com.tongping.server.session;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CastSessionService {
    private final Map<String, CastSession> sessions = new ConcurrentHashMap<>();

    public CastSession create(String deviceId) {
        // Close any existing active sessions for this device
        for (var entry : sessions.entrySet()) {
            CastSession s = entry.getValue();
            if (s.deviceId().equals(deviceId) && "ACTIVE".equals(s.status())) {
                sessions.put(entry.getKey(),
                    new CastSession(s.sessionId(), s.deviceId(), s.roomName(),
                        "CLOSED", s.startedAt(), Instant.now()));
            }
        }

        String sessionId = UUID.randomUUID().toString();
        String roomName = "cast_" + deviceId.replaceAll("[^a-zA-Z0-9_-]", "_") + "_" + sessionId.substring(0, 8);
        CastSession session = new CastSession(sessionId, deviceId, roomName, "ACTIVE", Instant.now(), null);
        sessions.put(sessionId, session);
        return session;
    }

    public CastSession get(String sessionId) {
        return sessions.get(sessionId);
    }

    public Collection<CastSession> all() {
        return sessions.values();
    }
}
