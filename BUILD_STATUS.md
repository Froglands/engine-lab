# Build status

CI build requested after correcting Android SDK setup. The first CI attempt failed before Gradle because setup-android tried to install the obsolete SDK package `tools`. The workflow now uses the runner-provided Android SDK and installs platform 35/build-tools 35.0.0 directly.

Audio assets: authentic CC0 field recordings are still pending packaging; no generated sound is represented as a real engine recording.
