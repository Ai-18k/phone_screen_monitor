package com.tongping.server.livekit;

import com.tongping.server.config.AppProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class LiveKitTokenService {
    private final AppProperties properties;

    public LiveKitTokenService(AppProperties properties) {
        this.properties = properties;
    }

    public String liveKitUrl() {
        return properties.getLivekit().getUrl();
    }

    public String publisherToken(String roomName, String identity) {
        return token(roomName, identity, true, false);
    }

    public String viewerToken(String roomName, String identity) {
        return token(roomName, identity, false, true);
    }

    private String token(String roomName, String identity, boolean canPublish, boolean canSubscribe) {
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(properties.getLivekit().getTokenTtlSeconds());

        Map<String, Object> videoGrant = new LinkedHashMap<>();
        videoGrant.put("roomJoin", true);
        videoGrant.put("room", roomName);
        videoGrant.put("canPublish", canPublish);
        videoGrant.put("canSubscribe", canSubscribe);
        videoGrant.put("canPublishData", true);

        SecretKey key = Keys.hmacShaKeyFor(properties.getLivekit().getApiSecret().getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .issuer(properties.getLivekit().getApiKey())
                .subject(identity)
                .issuedAt(Date.from(now))
                .notBefore(Date.from(now))
                .expiration(Date.from(exp))
                .claim("video", videoGrant)
                .signWith(key)
                .compact();
    }
}

