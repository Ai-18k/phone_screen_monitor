package com.tongping.server.api;

import com.tongping.server.livekit.LiveKitTokenService;
import com.tongping.server.session.CastSession;
import com.tongping.server.session.CastSessionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;

@RestController
@RequestMapping("/api/cast/sessions")
public class CastSessionController {
    private final CastSessionService sessions;
    private final LiveKitTokenService tokens;

    public CastSessionController(CastSessionService sessions, LiveKitTokenService tokens) {
        this.sessions = sessions;
        this.tokens = tokens;
    }

    @PostMapping
    CreateCastSessionResponse create(@Valid @RequestBody CreateCastSessionRequest request) {
        CastSession session = sessions.create(request.deviceId());
        String identity = "android_" + request.deviceId();
        return new CreateCastSessionResponse(
                session.sessionId(),
                session.roomName(),
                tokens.liveKitUrl(),
                tokens.publisherToken(session.roomName(), identity)
        );
    }

    @GetMapping
    Collection<CastSession> all() {
        return sessions.all().stream()
                .filter(s -> "ACTIVE".equals(s.status()))
                .toList();
    }

    public record CreateCastSessionRequest(@NotBlank String deviceId) {
    }

    public record CreateCastSessionResponse(
            String sessionId,
            String roomName,
            String liveKitUrl,
            String publisherToken
    ) {
    }
}
