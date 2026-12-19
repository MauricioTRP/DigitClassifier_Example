# DigitClassifier Example

A small Android app that recognizes a handwritten digit (0–9) drawn on screen. It uses a **Jetpack Compose** drawing canvas and an on-device **TensorFlow Lite** MNIST model (`mnist.tflite`) to classify the drawing in real time.

## Features

- **Draw on canvas** — freehand drawing with pointer input (white stroke on black background).
- **On-device digit classification** — runs a bundled MNIST TensorFlow Lite model locally (no network required).
- **Live prediction** — the predicted digit is updated when a stroke ends.
- **Clear canvas** — reset the drawing and prediction.

## How it works

1. `MainActivity` hosts a Compose screen with a drawing area, the predicted digit label, and a **Clear Canvas** button.
2. `DrawingCanvas` captures pointer down/move/up events and emits drawing actions (`OnNewPathStart`, `OnDraw`, `OnPathEnd`).
3. `DrawingViewModel` stores the current path and completed paths in `StateFlow` (`DrawingState`).
4. When a stroke ends (`OnPathEnd`), the ViewModel:
   - renders all paths to a `28x28` bitmap (white strokes on black background, scaled from the canvas size),
   - calls `DigitClassifier.classifyAsync(...)`,
   - updates `predictedDigit` in UI state.
5. `DigitClassifier` preprocesses the bitmap and runs inference with the generated ML Model Binding class (`Mnist`).

### Preprocessing / inference pipeline

- Input bitmap is converted to a `TensorImage` (`FLOAT32`).
- ImageProcessor applies:
  - resize to **28 x 28** (`BILINEAR`)
  - grayscale conversion
  - normalization (`NormalizeOp(0.0f, 255.0f)`)
- The processed tensor is passed to the MNIST model.
- The output probabilities are read and the index of the highest probability is returned as the predicted digit.

```text
Compose DrawingCanvas (pointer events)
        │
        ▼
DrawingViewModel (DrawingState: paths/currentPath/predictedDigit)
        │  on path end: render paths -> 28x28 bitmap
        ▼
DigitClassifier (TensorImage + ImageProcessor + Mnist.tflite)
        │
        ▼
Predicted digit (0-9) shown in UI
```

## Project structure

```text
app/src/main/java/com/softserveacademy/digitclassifier/
├── MainActivity.kt                 # Compose UI, ViewModel wiring, classifier lifecycle
├── DigitClassifier.kt              # TFLite model loading, preprocessing, inference
└── ui/
    ├── DrawingCanvas.kt            # Compose canvas + pointer input handling
    ├── DrawingViewModel.kt         # UI state/actions, bitmap rendering, prediction flow
    ├── DrawingViewModelFactory.kt   # ViewModel factory for DigitClassifier injection
    └── theme/                      # Material 3 theme

app/src/main/ml/
└── mnist.tflite                    # Bundled MNIST model (used via ML Model Binding)
```

## Tech stack

- **Language:** Kotlin
- **UI:** Jetpack Compose (Material 3)
- **Architecture:** MVVM-style UI state (`ViewModel` + `StateFlow`)
- **ML:** TensorFlow Lite / LiteRT with Android **ML Model Binding** (`mnist.tflite`)
- **Image preprocessing:** TensorFlow Lite Support (`TensorImage`, `ImageProcessor`)
- **Async:** Kotlin Coroutines (`Dispatchers.IO` for inference)
- **Build:** Gradle Kotlin DSL, version catalog
- **Android:** minSdk 24, targetSdk 36, Java 11

## Getting started

### Prerequisites

- Android Studio (recent stable)
- Android SDK
- JDK 11+

### Run

1. Clone the repository:
   ```bash
   git clone https://github.com/MauricioTRP/DigitClassifier_Example.git
   ```
2. Open the project in Android Studio and let Gradle sync.
3. Run the `app` configuration on an emulator or device.
4. Draw a digit on the black canvas and see the predicted value below it.

## Notes & possible next improvements

- Show prediction confidence/probabilities (not only the top digit).
- Skip inference for empty canvases and add optional debounce/throttling.
- Add a small "model info" note (training source/accuracy) for the bundled MNIST model.
- Consolidate TensorFlow Lite / LiteRT dependencies to the minimal required set.
- Add unit tests for preprocessing/bitmap scaling and UI tests for the drawing flow.

## Author

**Mauricio Fuentes** — [github.com/MauricioTRP](https://github.com/MauricioTRP)
