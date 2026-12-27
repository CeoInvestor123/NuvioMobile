# Native casting test branch

Baseline: official Nuvio Mobile 1.1.0-beta.12 (a0c3c417). This fork uses a distinct Android package ID for side-by-side testing.

## Implemented in this initial change

Android Google Cast sender for direct, receiver-readable MP4/WebM/HLS/DASH over HTTP(S), using the default Google receiver. Explicit receiver selection and Send video, resume position, play/pause, and disconnect. Local playback is paused only after successful load acknowledgement; receiver decode success and progress synchronization still require validation. Sources requiring credentials, custom headers, DRM, a separate audio URL, P2P, or URL query/fragment are intentionally excluded from this initial direct-media test. Use personal or authorized test media only.

## Remaining in the integrated test

- Android build, physical Chromecast and Pocket TV Pro compatibility, and account/deep-link regression checks.
- Device-independent menu and DLNA discovery/playback, with compatibility checks.
- Paired, authenticated LAN receiver for Legacy 2.1.0 on Samsung/Freestyle, and corresponding sender adapter.
- Roku receiver prototype subject to supported Roku APIs (no third-party ECP commands), with manual launch if required.
- Bidirectional progress/seek, track selection, codec handling and disconnect/recovery.
- UI localization and polish.

No APK has been produced by this initial commit. Do not represent other targets as supported until actual receiver testing succeeds.
