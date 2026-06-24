package com.tongping.server;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiFlowTest {
    @Autowired
    private TestRestTemplate rest;

    @Test
    void deviceSessionViewerAndControlFlow() {
        ResponseEntity<Map> deviceResponse = rest.postForEntity(
                "/api/devices/register",
                Map.of("androidId", "test-device", "deviceName", "Test Android"),
                Map.class
        );
        assertThat(deviceResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        String deviceId = (String) deviceResponse.getBody().get("deviceId");

        ResponseEntity<Map> sessionResponse = rest.postForEntity(
                "/api/cast/sessions",
                Map.of("deviceId", deviceId),
                Map.class
        );
        assertThat(sessionResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        String sessionId = (String) sessionResponse.getBody().get("sessionId");

        ResponseEntity<Map> viewerResponse = rest.postForEntity(
                "/api/viewer/join",
                Map.of("sessionId", sessionId, "viewerId", "viewer1"),
                Map.class
        );
        assertThat(viewerResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((String) viewerResponse.getBody().get("viewerToken")).isNotBlank();

        ResponseEntity<Map> commandResponse = rest.postForEntity(
                "/api/control/sessions/" + sessionId + "/commands",
                Map.of("type", "MUTE_AUDIO"),
                Map.class
        );
        assertThat(commandResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        String commandId = (String) commandResponse.getBody().get("commandId");

        ResponseEntity<Map> nextResponse = rest.getForEntity(
                "/api/control/devices/" + deviceId + "/next",
                Map.class
        );
        assertThat(nextResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(nextResponse.getBody().get("type")).isEqualTo("MUTE_AUDIO");

        ResponseEntity<Map> ackResponse = rest.exchange(
                "/api/control/commands/" + commandId + "/ack",
                HttpMethod.POST,
                new HttpEntity<>(Map.of("success", true)),
                Map.class
        );
        assertThat(ackResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(ackResponse.getBody().get("status")).isEqualTo("COMPLETED");
    }
}
