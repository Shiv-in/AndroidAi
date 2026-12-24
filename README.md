# Android AI Hub 🤖✨
> A production-grade Android application showcasing interactive Generative AI experiences powered by **Google Gemini 3.5 Flash**, **Firebase AI**, **Jetpack Compose**, and **Material 3**. Built as part of **#31DaysOfAndroidAI**.

---

## 🌟 Overview

**Android AI Hub** is a unified playground and suite of 5 interactive AI-powered feature modules built with modern Android development practices, clean architecture, reactive StateFlow UI states, and robust production-safety error handling.

---

## 🚀 Feature Highlights

### 1. 🤖 Android AI Hub Dashboard
* **Dynamic Grid Hub**: Feature cards organizing all AI modules with smooth navigation.
* **Branded UI**: Custom app launcher icon and in-app branding logo.

### 2. 💬 Real-Time Streaming Chat
* **Streaming Responses**: Streams Gemini 3.5 Flash replies live using `generateContentStream()`.
* **Performance Metrics**: Tracks Time-To-First-Token (**TTFT in ms**) and total generation duration (**Total in s**).
* **Token Counters**: Pre-calculates prompt token usage (`countTokens()`) before streaming.
* **Control**: Disables single-tap send button during generation and provides live Cancellation support.

### 3. 🎛️ Sampling Playground
* **Dynamic LLM Next-Word Probabilities**: Enter any custom prompt to query Gemini for top candidate next-word predictions and logit scores.
* **Live Parameters**: Interactive sliders for **Temperature** (0.1–2.0), **Top-K** (1–6), and **Top-P** (0.1–1.0).
* **Live Word Bars**: Visual probability bars that update in real time and grey out filtered tokens.
* **20-Word Distribution Sampling**: Monte-Carlo sampling button demonstrating parameter effects on text generation.

### 4. 🔥 Roast My Code
* **Senior AI Code Reviewer**: Custom persona roasting Kotlin code with constructive fixes.
* **Prompt Engineering Modes**: Filter chips for `Plain`, `Persona`, and `Persona + Examples`.
* **Animated Score Counter**: Animated 0–10 score count-up with dynamic colors (Red 0–4, Amber 5–7, Green 8–10).
* **Graphics Capture & Share**: Captures the dark roast card into a PNG bitmap using Compose `rememberGraphicsLayer()` and shares via `FileProvider`.

### 5. 🎯 Mock Technical Interviewer
* **Structured 5-Question Session**: Interactive technical interview tailored by topic and level (Junior, Mid, Senior).
* **Segmented Progress & Token Meter**: 5-step progress bar, real-time token count, cost estimation, and request token bar visualization.
* **Memory Comparison**: Side-by-side comparison scorecard evaluating **Full Memory** vs **Last 3 Turns** context.
* **Shareable Scorecard**: Exports interview scorecard PNG cards for social sharing.

### 6. 🏆 AI Crorepati Quiz Game
* **TV Quiz Show Feel**: Dark quiz theme with gold prize ladder (`₹1,000` to `₹1 Crore`).
* **Hardness Level Slider**: 1 to 10 difficulty slider (`Easy`, `Medium`, `Hard`, `Master`) driving AI question generation.
* **Structured Output**: Uses Firebase AI `responseSchema` for valid JSON quiz data parsing.
* **Lifelines**: `50:50` (removes 2 wrong options) and `Ask the AI` (queries a secondary model for single-line hints without naming the answer).

---

## 🛡️ Production Safety & Architecture

* **Exponential Backoff Retry (`withRetry`)**: Automatically retries transient network/server errors (`IOException`, `QuotaExceededException`, `ServerException`).
* **Offline Detection**: Pre-checks `Context.isNetworkAvailable()` to instantly surface offline messages without making model calls.
* **Error Mapping (`AiError`)**: Maps exceptions to clean UI states (`Temporary` vs `Permanent` errors) with dedicated **Retry** cards.
* **Firebase App Check**:
  * **Debug Builds**: Uses `DebugAppCheckProviderFactory` with fixed v4 UUID debug tokens.
  * **Release Builds**: Automatically switches to `PlayIntegrityAppCheckProviderFactory` for Google Play verification.
* **Clean Package Architecture**: Organized into domain feature packages (`chat`, `crorepati`, `dashboard`, `interview`, `roast`, `sampler`, `safety`).

---

## 🛠️ Tech Stack & Libraries

* **Language**: Kotlin 2.1.0+
* **UI Framework**: Jetpack Compose with Material 3
* **Architecture**: ViewModel, StateFlow, Coroutines, Clean Architecture
* **AI Engine**: Firebase AI (Google AI SDK - Gemini 3.5 Flash)
* **Security**: Firebase App Check (Play Integrity & Debug Provider)
* **Image Capture**: Compose `rememberGraphicsLayer()` & Android `FileProvider`

---

## 💻 Getting Started

### Prerequisites
* Android Studio Jellyfish (2024.1.1) or newer
* JDK 17
* Android SDK 34+

### Setup Instructions
1. **Clone the repository**:
   ```bash
   git clone https://github.com/Shiv-in/AndroidAi.git
   cd AndroidAi
   ```

2. **Firebase Setup**:
   * Add your `google-services.json` file inside the `app/` folder.
   * Register your app's SHA-1 and SHA-256 fingerprints in the Firebase Console.

3. **Build & Run**:
   * Open the project in Android Studio.
   * Sync Gradle and run the app on an Android device or emulator.

---

## 👤 Author

* **Shiv-in** - [GitHub Profile](https://github.com/Shiv-in)
* Developed for **#31DaysOfAndroidAI**

---

## 📄 License

This project is open-source and available under the [MIT License](LICENSE).
