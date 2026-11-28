# Mafalda AI

Mafalda AI is an independently installable Android variant of this project. It keeps the original
MIT licence and all device-agent features while using its own package identity:
`io.github.jprmagalhaes.mafalda`.

## Native compatibility

The Kotlin namespace (`com.jarvis.mobile`), JNI class path, exported JNI symbols and native library
name (`libjarvis_llama.so`) intentionally remain unchanged. The independent Android
`applicationId` is sufficient for side-by-side installation and avoids breaking native inference.

## Voice

Settings → Voice offers Portuguese (`pt-PT`) and English (`en-US`), plus a feminine-preferred or
system-default voice profile. Android TTS engines do not expose a standard gender field, so the
feminine profile chooses the best matching installed voice using locale, known voice identifiers,
offline availability and engine quality. The exact result depends on voices installed on the phone.

## Verification

The build workflow runs unit tests, creates debug and minified release APKs, and publishes
`mafalda-ai-debug.apk` together with `mafalda-ai-debug.apk.sha256`. Verify with:

```text
sha256sum -c mafalda-ai-debug.apk.sha256
```

The original `LICENSE` is retained without modification.
