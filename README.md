# ML Kit Demo — Android Sentiment Analyzer

An Android app that classifies text as positive or negative, fully on-device with no internet required.

## Features

- **Sentiment Analysis** — positive/negative classification with confidence score
- **Language Detection** — identifies the language of the input text
- **On-device inference** — no internet needed, everything runs locally
- **5 quick examples** — tap a chip to instantly run inference

## Setup

1. Open Android Studio → **File → Open** → select the `MLKitDemo` folder
2. Let Gradle sync (first run will download dependencies)
3. Connect a device or start an emulator (API 23+)
4. Hit **Run ▶**

## Project Structure

```
MLKitDemo/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/mlkitdemo/
│       │   └── MainActivity.kt
│       └── res/
│           ├── layout/activity_main.xml
│           └── values/
│               ├── colors.xml
│               ├── strings.xml
│               └── themes.xml
├── build.gradle
├── settings.gradle
└── gradle.properties
```

## Dependencies

```groovy
// Language Detection (ML Kit)
implementation 'com.google.mlkit:language-id:17.0.6'
```

## License

Apache 2.0

