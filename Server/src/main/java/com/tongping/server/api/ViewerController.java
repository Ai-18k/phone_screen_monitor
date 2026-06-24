package com.tongping.server.api;

import com.tongping.server.livekit.LiveKitTokenService;
import com.tongping.server.session.CastSession;
import com.tongping.server.session.CastSessionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/viewer")
public class ViewerController {
    private final CastSessionService sessions;
    private final LiveKitTokenService tokens;

    public ViewerController(CastSessionService sessions, LiveKitTokenService tokens) {
        this.sessions = sessions;
        this.tokens = tokens;
    }

    @PostMapping("/join")
    JoinResponse join(@Valid @RequestBody JoinRequest request) {
        CastSession session = sessions.get(request.sessionId());
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "cast session not found");
        }

        String identity = "viewer_" + request.viewerId();
        return new JoinResponse(
                session.roomName(),
                tokens.liveKitUrl(),
                tokens.viewerToken(session.roomName(), identity)
        );
    }

    public record JoinRequest(@NotBlank String sessionId, @NotBlank String viewerId) {
    }

    public record JoinResponse(String roomName, String liveKitUrl, String viewerToken) {
    }
}

