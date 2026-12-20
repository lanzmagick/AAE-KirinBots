# AAE-KirinBots

**Android Audio Enhancer for KirinBots**

AAE-KirinBots is an Android-only audio-processing component intended to improve the clarity and consistency of music audio sent by the Android edition of KirinBots to Discord voice channels.

## Project boundaries

- Android only. Desktop, Node.js, and Python editions are out of scope.
- Focus on processing decoded audio frames (PCM) from the existing KirinBots music pipeline.
- yt-dlp and FFmpeg remain owned and managed by KirinBots. This project will not bundle duplicate copies of either engine.
- This project is not a downloader, music player, Discord bot, microphone injector, or system-wide audio enhancer.
- The existing KirinBots and Kirin Audio repositories must remain untouched during standalone development.
- Integration must use an existing supported KirinBots API, extension point, or adapter contract. The availability of a safe PCM integration point must be verified before implementation is considered complete.

## Intended processing

The planned processing chain may include:

1. PCM format validation and channel handling.
2. Sample-rate conversion only when required by the host voice pipeline.
3. Gentle equalization and clarity tuning.
4. Loudness management and dynamics control.
5. Peak limiting to reduce clipping and harsh distortion.
6. Output validation and bypass/fallback to the original PCM stream.

Processing must preserve timing and avoid unnecessary buffering. Audio must not be artificially upscaled or described as losslessly improved when the source does not contain that information.

## Integration target

The intended end-user experience is one KirinBots Android APK. AAE should be packaged as an internal Android component/library rather than requiring users to install a second application.

The exact library/API boundary will be selected after inspecting the Android edition's existing integration surface. No changes to the KirinBots repository are authorized as part of standalone AAE development.

## Development status

This repository is in initial planning. No audio-processing implementation or compatibility claim is complete yet.

See [roadmap.txt](roadmap.txt) for planned work.

## License

The original code and documentation in this repository are licensed under the MIT License. See [LICENSE](LICENSE).

Third-party libraries and native components retain their own licenses and notices.
