# Tongping Android Client

Android client for:

```text
MediaProjection -> LiveKit Android SDK -> LiveKit SFU
```

Build with Android Studio or Gradle:

```powershell
.\build-client.ps1
```

Install through ADB:

```powershell
.\install-silent-adb.ps1 -ApkPath .\app\build\outputs\apk\debug\app-debug.apk
```

Important Android constraints:

- Screen capture requires user MediaProjection permission.
- Background casting requires a foreground service and visible notification.
- Ordinary apps cannot silently install themselves. Silent installation requires ADB, root, Device Owner, or MDM.
