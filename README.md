# Tongping

Android real-time screen casting system.

Architecture:

```text
Android MediaProjection -> WebRTC Publisher -> LiveKit SFU -> Web/PC Viewer
                                  ^
                                  |
                      Spring Boot Signaling/API
```

Directories:

```text
Client/  Android client
server/  Spring Boot signaling/control server and deployment files
```

Notes:

- Spring Boot does not forward audio/video frames.
- Media is transported by WebRTC through LiveKit SFU.
- Android screen capture requires user MediaProjection consent.
- Normal Android apps cannot silently install themselves. `Client/install-silent-adb.ps1` is for ADB, root, device-owner, or MDM controlled devices.

Build:

```powershell
.\server\build-server.ps1
.\Client\build-client.ps1
```

Run local API server:

```powershell
.\server\run-local.ps1
```

Run local LiveKit + API server:

```powershell
.\start-all-local.ps1
```

APK output:

```text
Client\app\build\outputs\apk\debug\app-debug.apk
```
"# monitor-phone-Side-by-side" 
"# monitor-phone-Side-by-side" 
