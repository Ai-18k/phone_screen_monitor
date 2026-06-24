# Tongping Server

Spring Boot signaling/control server for the Android -> LiveKit -> Web/PC casting architecture.

Run locally:

```powershell
.\build-server.ps1
.\run-local.ps1
```

Run media stack:

```powershell
cd deploy
Copy-Item .env.example .env
# Edit .env: LIVEKIT_PUBLIC_URL must be reachable by Android and Web/PC.
docker compose up --build
```

Run LiveKit without Docker:

```powershell
.\start-livekit-local.ps1
```

Core endpoints:

```text
POST /api/devices/register
POST /api/devices/heartbeat
GET  /api/devices
POST /api/cast/sessions
POST /api/viewer/join
```

Media is not proxied by Spring Boot. Android and viewers connect to LiveKit directly using tokens issued by this service.
