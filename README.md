# RYUZEE ENGINE LAB — Native Android MVP

Aplikasi simulator mesin Android native Java (bukan WebView).

## Fitur MVP
- Kontrol gas slider.
- Rem dan kopling native dengan event multi-touch.
- Pola gigi motor, mobil bensin, dan truk diesel.
- RPM, speed, starter, engine stall, dan sintesis audio mesin.

## Status audio
Versi awal memakai sintesis real-time AudioTrack, bukan rekaman mesin asli. Target berikutnya adalah audio sampel legal/berlisensi untuk idle, akselerasi, deselerasi, dan limiter, lalu blending/crossfade berdasarkan RPM. Sampel harus memiliki izin penggunaan dan redistribusi yang jelas.

## Build di Termux + Ubuntu proot
Persyaratan: JDK 17, Gradle 8.9+, Android SDK Platform 35 dan Build Tools 35.

```bash
export ANDROID_HOME=$HOME/Android/Sdk
bash build-termux-ubuntu.sh
```

APK debug: `app/build/outputs/apk/debug/app-debug.apk`.

Catatan: Gradle wrapper belum disertakan. Ini source MVP dan belum diklaim berhasil build/test.
