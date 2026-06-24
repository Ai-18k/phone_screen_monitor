package com.tongping.server.api;

import com.tongping.server.control.ControlCommand;
import com.tongping.server.control.ControlCommandService;
import com.tongping.server.session.CastSession;
import com.tongping.server.session.CastSessionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@RestController
@RequestMapping("/api/control")
public class ControlController {
    private static final Set<String> ALLOWED_COMMANDS = Set.of("STOP_CAST", "MUTE_AUDIO", "UNMUTE_AUDIO");

    private final ControlCommandService commands;
    private final CastSessionService sessions;

    public ControlController(ControlCommandService commands, CastSessionService sessions) {
        this.commands = commands;
        this.sessions = sessions;
    }

    @PostMapping("/sessions/{sessionId}/commands")
    ControlCommand create(
            @PathVariable String sessionId,
            @Valid @RequestBody CreateCommandRequest request
    ) {
        CastSession session = sessions.get(sessionId);
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "cast session not found");
        }
        String type = request.type().toUpperCase();
        if (!ALLOWED_COMMANDS.contains(type)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "unsupported command");
        }
        return commands.create(session.deviceId(), type);
    }

    @GetMapping("/devices/{deviceId}/next")
    ResponseEntity<ControlCommand> next(@PathVariable String deviceId) {
        ControlCommand command = commands.poll(deviceId);
        return command == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(command);
    }

    @PostMapping("/commands/{commandId}/ack")
    ControlCommand acknowledge(
            @PathVariable String commandId,
            @Valid @RequestBody AcknowledgeRequest request
    ) {
        ControlCommand command = commands.complete(commandId, request.success());
        if (command == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "command not found");
        }
        return command;
    }

    @GetMapping("/commands/{commandId}")
    ControlCommand get(@PathVariable String commandId) {
        ControlCommand command = commands.get(commandId);
        if (command == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "command not found");
        }
        return command;
    }

    public record CreateCommandRequest(@NotBlank String type) {
    }

    public record AcknowledgeRequest(boolean success) {
    }
}

