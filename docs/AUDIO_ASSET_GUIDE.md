# Audio asset pipeline

The current prototype synthesizes a simple tone and does not yet play authentic engine recordings.

## Planned asset layout
Use original recordings or recordings whose license explicitly permits modification, redistribution, and inclusion in an APK.

```
app/src/main/assets/engine_sounds/
  motorcycle_4stroke/
    idle.wav
    low_rpm.wav
    mid_rpm.wav
    high_rpm.wav
    limiter.wav
  car_petrol/
    idle.wav
    low_rpm.wav
    mid_rpm.wav
    high_rpm.wav
  truck_diesel/
    idle.wav
    low_rpm.wav
    mid_rpm.wav
    high_rpm.wav
```

## Recording requirements
- Prefer clean mono/stereo PCM WAV, 44.1 kHz or 48 kHz.
- Record steady RPM bands and separate acceleration/deceleration transitions.
- Record at a safe distance; avoid clipping, wind noise, speech, and music.
- Keep loop points seamless, with a short fade/crossfade if required.
- Record vehicle type, engine configuration, RPM range, sample rate, source, author, license, and attribution in a metadata file.

## Licensing gate
Do not commit scraped YouTube/TikTok audio or commercial game recordings. Confirm the source license permits redistribution in source repositories and compiled applications. Add attribution and license text where required. If permission is unclear, do not package the recording.

## Runtime implementation target
Decode WAV assets to PCM and implement RPM-band crossfades with throttle-sensitive attack/release layers. Add pitch variation only within a reasonable range; pitch-shifting one idle recording is not a substitute for properly recorded RPM layers.
