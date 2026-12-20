# AAE-KirinBots

**Android Audio Enhancer for KirinBots**

AAE-KirinBots is an Android library that supplies a controlled audio-enhancement
filter chain for the Android KirinBots music pipeline.

## Scope

- Android only. Desktop, Node.js and Python editions are not targets.
- Improve clarity and peak control before audio is encoded for Discord voice.
- Reuse the FFmpeg engine already present in KirinBots.
- Do not bundle or duplicate yt-dlp, FFmpeg, FFmpegKit, Opus or Discord voice.
- Do not touch the existing KirinBots or Kirin Audio repositories during
  standalone AAE development.
- Ship as an Android library (AAR), not as a second application.

## Integration discovery

The current Android KirinBots music pipeline was inspected read-only:

1. Existing yt-dlp code resolves the audio source.
2. Existing FFmpeg decodes the source, applies the `-af` filters, converts to
   48 kHz stereo and encodes Opus.
3. The Ogg parser extracts Opus packets.
4. Koe/DAVE sends those packets through the existing Discord voice connection.

The existing pipeline exposes an FFmpeg filter-list integration point rather
than a PCM callback. AAE supplies safe, fixed filter expressions for that point.
It does not create a second decoder/encoder pipeline.

See [KirinBots integration contract](docs/KIRINBOTS_INTEGRATION.md).

## API presets

| Preset | Purpose |
|---|---|
| `OFF` | Bypass AAE; preserve existing audio filters |
| `BALANCED` | Gentle cleanup, presence EQ, dynamics control and peak limiting |
| `CLARITY` | Slightly stronger presence tuning with dynamics control and limiting |
| `DYNAMIC` | Mild dynamics control for tracks with wider level differences |

Example:

```kotlin
val filters = AudioEnhancer.appendFilters(
    existingFilters,
    AudioEnhancer.Preset.CLARITY
)
```

The API returns an immutable list. The host must retain its strict FFmpeg
filter allow-list and explicitly accept only expressions for which
`AudioEnhancer.isSupportedFilter(filter)` returns true.

## Build

Requirements: JDK 17, Android SDK Platform 36 and Build Tools 36.0.0, and
Gradle 9.6.0.

```bash
gradle :audio-enhancer:testDebugUnitTest
gradle :audio-enhancer:lintRelease
gradle :audio-enhancer:assembleRelease
```

AGP 9 creates the Android library's host-side unit-test component for the
debug variant by default. The CI workflow uses `testDebugUnitTest` for this
reason.

The Android library output is:

`audio-enhancer/build/outputs/aar/audio-enhancer-release.aar`

## Packaging behavior

AAE is not a user-installed app. Once the KirinBots Android build references
the AAR, it is packaged inside the existing KirinBots APK. The host app still
needs a dependency declaration and API call; this standalone repository
cannot add code to another repository without changing that host build.

No changes have been made to `Lanzkila/Kirin-Bots` or `Lanzkila/Kirin-Audio`.

## Development status

The Android library module, fixed filter presets, allow-list API, integration
contract and JVM unit tests have been added. The CI task selection has been
corrected for AGP 9; full Gradle tests, lint and AAR assembly must pass before
the library can be considered verified. FFmpegKit-on-device compatibility,
integration into the final APK and live Discord A/B listening tests remain
pending.

See [roadmap.txt](roadmap.txt).

## License

Original AAE source and documentation are licensed under the MIT License.
See [LICENSE](LICENSE). Third-party components retain their respective
licenses and notices.
