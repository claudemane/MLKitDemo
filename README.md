# ML Kit Demo — Android Text Classification

Полноценный Android-проект с ML Kit Text Classification и Language Detection.

## Что умеет апп

- **Sentiment Analysis** — positive / negative классификация текста
- **Language Detection** — определение языка введённого текста  
- **On-device inference** — никакого интернета не нужно, всё работает локально
- **Latency** — обычно 5–20ms на современных устройствах
- **5 готовых примеров** — нажми на чип и сразу запусти инференс

## Быстрый старт

### Требования
- Android Studio Hedgehog (2023.1.1) или новее
- Android SDK 34
- Kotlin 1.9.x
- Gradle 8.4

### Установка

1. Открой Android Studio → **File → Open** → выбери папку `MLKitDemo`
2. Дай Gradle синхронизироваться (первый раз скачает зависимости)
3. Подключи устройство или запусти эмулятор (API 23+)
4. Нажми **Run ▶**

## Структура проекта

```
MLKitDemo/
├── app/
│   ├── build.gradle                     ← зависимости ML Kit
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/mlkitdemo/
│       │   └── MainActivity.kt          ← вся логика ML Kit
│       └── res/
│           ├── layout/activity_main.xml ← UI
│           └── values/
│               ├── colors.xml           ← тёмная тема
│               ├── strings.xml
│               └── themes.xml
├── build.gradle
├── settings.gradle
└── gradle.properties
```

## Зависимости

```groovy
// Sentiment Analysis
implementation 'com.google.mlkit:text-classification:0.0.1-alpha1'

// Language Detection
implementation 'com.google.mlkit:language-id:17.0.4'
```

## Как работает ML Kit Text Classification

```
Текст → Tokenizer → TFLite модель → Softmax → [positive: 0.92, negative: 0.08]
```

- Модель: pretrained на English sentiment dataset
- Runtime: TensorFlow Lite (встроен в ML Kit)
- Размер модели: ~900KB (загружается из Google Play Services)
- Inference: полностью на устройстве, без сети

## Расширение

Хочешь добавить другие ML Kit фичи?

| Фича | Зависимость |
|------|-------------|
| Object Detection | `com.google.mlkit:object-detection:17.0.1` |
| Face Detection | `com.google.mlkit:face-detection:16.1.5` |
| Barcode Scanning | `com.google.mlkit:barcode-scanning:17.2.0` |
| Smart Reply | `com.google.mlkit:smart-reply:17.0.3` |
| Translation | `com.google.mlkit:translate:17.0.2` |

## Лицензия

Apache 2.0
