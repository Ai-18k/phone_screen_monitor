package com.tongping.server.control;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

@Service
public class ControlCommandService {
    private final Map<String, Queue<ControlCommand>> queues = new ConcurrentHashMap<>();
    private final Map<String, ControlCommand> commands = new ConcurrentHashMap<>();

    public ControlCommand create(String deviceId, String type) {
        ControlCommand command = new ControlCommand(
                UUID.randomUUID().toString(),
                deviceId,
                type,
                "PENDING",
                Instant.now(),
                null
        );
        commands.put(command.commandId(), command);
        queues.computeIfAbsent(deviceId, ignored -> new ConcurrentLinkedQueue<>()).offer(command);
        return command;
    }

    public ControlCommand poll(String deviceId) {
        Queue<ControlCommand> queue = queues.get(deviceId);
        if (queue == null) {
            return null;
        }
        ControlCommand command = queue.poll();
        if (command == null) {
            return null;
        }
        ControlCommand delivered = new ControlCommand(
                command.commandId(),
                command.deviceId(),
                command.type(),
                "DELIVERED",
                command.createdAt(),
                null
        );
        commands.put(delivered.commandId(), delivered);
        return delivered;
    }

    public ControlCommand complete(String commandId, boolean success) {
        ControlCommand existing = commands.get(commandId);
        if (existing == null) {
            return null;
        }
        ControlCommand completed = new ControlCommand(
                existing.commandId(),
                existing.deviceId(),
                existing.type(),
                success ? "COMPLETED" : "FAILED",
                existing.createdAt(),
                Instant.now()
        );
        commands.put(commandId, completed);
        return completed;
    }

    public ControlCommand get(String commandId) {
        return commands.get(commandId);
    }
}

