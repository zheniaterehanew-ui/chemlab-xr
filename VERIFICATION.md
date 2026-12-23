# ChemLab XR — Build & Release Verification

## Reproducible Build Commands
```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

## Release Artifact
- **APK:** `ChemLabXR-v1.0.apk` (`32.69 MB`), published on GitHub Releases (`v1.0.0`).
- **Offline & Privacy Safe:** Runs 100% locally on PICO OS 6 with zero external network permissions, zero telemetry collection, and zero API keys.
- **Visual QA:** Verified in 1080p volumetric `--spatial` capture across Ball-and-Stick, Van der Waals, and parallax viewpoints (`demo/chemlab_*.png`).
