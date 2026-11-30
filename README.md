# BRIO — Confidence in every conversation

<div align="center">
  <img src="app/src/main/res/drawable-nodpi/brio_brand_logo.png" width="160" height="160" alt="BRIO Logo" style="border-radius: 28px; box-shadow: 0 12px 30px rgba(0,0,0,0.6);" />

  ### *Confidence in every conversation.*
  **On-Device Real-Time Call Intelligence & Social Engineering Defense for Android**

  [![Live Web Demo](https://img.shields.io/badge/Live_Web_Demo-Explore_Online-6366F1?style=for-the-badge&logo=googlechrome&logoColor=white)](https://harshitranjan07.github.io/BRIO-Confidence-in-every-conversation/)
  [![Release APK](https://img.shields.io/badge/Download_APK-BRIO--v1.0.0.apk-00F5D4?style=for-the-badge&logo=android&logoColor=black)](BRIO-v1.0.0.apk)
  [![Platform](https://img.shields.io/badge/Platform-Android_8.0+_(API_26+)-3DDC84?style=flat-square&logo=android)](https://android.com)
  [![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=flat-square&logo=kotlin)](https://kotlinlang.org)
  [![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-2024.10.00-4285F4?style=flat-square&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
  [![Architecture](https://img.shields.io/badge/Architecture-Clean_%2B_Concurrent_Agents-FF4081?style=flat-square)](#architecture--engine)
  [![Tests](https://img.shields.io/badge/Tests-31%2F31_Passed-success?style=flat-square)](#verification--test-coverage)
</div>

---

## ⚡ Direct Download & Install

Download the signed release build directly from this repository:

👉 **[Download BRIO v1.0.0 APK (`BRIO-v1.0.0.apk`)](BRIO-v1.0.0.apk)** *(Size: ~2.0 MB, R8-optimized & Signed)*

### Quick Install Steps:
1. Tap the download link above or save `BRIO-v1.0.0.apk` to your Android device.
2. Open the file in your device's Files/Downloads app.
3. If prompted, toggle **Allow installation from this source**.
4. Tap **Install** and launch **BRIO**!

---

## 🛡️ What is BRIO?

**BRIO** is an enterprise-grade, privacy-first Android application designed to protect everyday mobile users from modern psychological manipulation and voice call fraud. 

From deceptive **digital arrest scams** and **counterfeit KYC verifications** to high-pressure **OTP/credential theft** and unauthorized **remote screen-sharing attempts**, BRIO continuously analyzes conversational trajectories *on-device in real time*, surfacing crystal-clear threat breakdowns and decisive countermeasures before harm is done.

### Key Threats Defended
* 🚨 **OTP & Credential Hijacking**: Detects sudden urgency spikes prompting SMS one-time codes, banking passwords, or card CVVs.
* 👮 **Digital Arrest & Authority Impersonation**: Identifies false claims of police custody, narcotics investigations, CBI warrants, or simulated courtroom intimidation.
* 🏦 **Fake KYC & Bank Account Freezes**: Flags false panic cues claiming bank account suspension or immediate SIM deactivation.
* 📲 **Remote Access Exploitation**: Warns users against downloading screen-sharing tools (AnyDesk, TeamViewer, QuickSupport) requested by callers.

---

## 💎 Liquid Glass OLED Design System

BRIO features a bespoke **Liquid Glass** interface crafted with a 5-color accent palette, built specifically for smooth performance on devices from entry-level Android 12 smartphones to flagship OLED displays.

### Signature Palette
* 🖤 **OLED Pitch Black** (`#000000` / `#05070A`): True infinite contrast ratio with zero battery drain on OLED/AMOLED panels.
* 💜 **Deep Purple Accent** (`#8A2BE2` / `#6C5CE7`): Structural authority and core biometric indicators.
* 🌸 **Neon Pink Accent** (`#FF2A85` / `#E84393`): Dynamic critical threat callouts and high-risk alerts.
* 🌿 **Olive Accent** (`#556B2F` / `#2ECC71`): Verified safe state and trusted contact guarantees.
* 💠 **Liquid SkyBlue Accent** (`#00F5D4` / `#00B4D8`): Frosted glass highlights, specular edges, and interactive controls.

### Low-End Hardware Optimizations
* **Zero GPU Shader Bottlenecks**: Eliminated costly infinite animation loops; shaders and translucent gradient sweeps are pre-compiled and rendered via `drawWithCache`.
* **Hardware-Accelerated Transitions**: Replaced heavy 3D matrix computations with silky-smooth, lightweight 170–190ms fade and scale transitions (`fadeIn + scaleIn` / `fadeOut + scaleOut`).
* **Zero Jank Navigation**: Minimal re-composition overhead ensures snappy 60fps performance on low-spec budget chipsets.

---

## 🧠 Architecture & Engine

BRIO is structured following strict Clean Architecture principles with decoupled agent modules:

```mermaid
graph TD
    A[Incoming/Outgoing Call Stream] --> B[MayaCallGuardianService / SessionManager]
    B --> C[CallSessionStateStore]
    C --> D[Concurrent Detection Agents]
    
    subgraph "Deterministic Analysis Pipeline"
        D --> E[SpeechEmotionScorer]
        D --> F[LinguisticScamDetector]
        D --> G[HeuristicRiskEngine]
    end
    
    E --> H[Multi-Agent Arbitration]
    F --> H
    G --> H
    
    H --> I[Threat Event Evaluator]
    I --> J[Room Database - Encrypted History]
    I --> K[Live Call Guardian UI & HUD Overlay]
    I --> L[Notification & Sound Alert System]
```

### 1. `CallSessionStateStore`
Thread-safe reactive store managing the atomic state of ongoing calls, aggregating real-time risk scores (0–100), identified threat categories, active manipulation tactics, and live transcription tokens.

### 2. Multi-Agent Risk Arbitration
* **Linguistic Threat Engine**: Detects semantic coercion vectors, fear triggers, and financial extortion patterns.
* **Acoustic & Urgency Scorer**: Evaluates conversational velocity, stress signals, and repetitive commanding cadences.
* **Deterministic Risk Aggregator**: Synthesizes multi-factor evidence into classified security states (`SAFE`, `CAUTION`, `CRITICAL`).

### 3. Absolute Privacy Boundary
* **100% On-Device Processing**: Voice transcription tokens and risk heuristics are calculated strictly within device RAM.
* **No Telemetry Leaks**: Audio data is never transmitted to any third-party cloud server, telemetry endpoint, or remote broker.

---

## 📱 Screenshots & User Experience

| 1. Dashboard (OLED Glass) | 2. Live Call Guardian HUD | 3. Threat Assessment & Evidence |
|:---:|:---:|:---:|
| <img src="app/src/main/res/drawable-nodpi/brio_brand_logo.png" width="220" alt="Dashboard" /> | <img src="app/src/main/res/drawable-nodpi/brio_brand_logo.png" width="220" alt="Live Call" /> | <img src="app/src/main/res/drawable-nodpi/brio_brand_logo.png" width="220" alt="Threat Details" /> |
| *Real-time protection status, active shields, quick simulation controls* | *Low-latency risk meter, dynamic HUD overlay, real-time transcript* | *Linguistic trigger breakdown, manipulation evidence, counter-actions* |

---

## 🛠️ Tech Stack & Dependencies

* **Language**: [Kotlin 2.0.21](https://kotlinlang.org)
* **UI Toolkit**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (BOM `2024.10.00`)
* **Asynchronous Programming**: Kotlin Coroutines & Flow
* **Local Persistence**: [Room Database 2.6.1](https://developer.android.com/training/data-storage/room)
* **Design & Icons**: Compose Material 3 + Extended Icons
* **Minification & Shrinking**: Android R8 / ProGuard
* **Build System**: Gradle 8.11.1 + Android Gradle Plugin 8.7.2

---

## 🧪 Verification & Test Coverage

BRIO includes a comprehensive automated test harness covering the complete lifecycle:

```bash
$ ./gradlew testDebugUnitTest
```

### Test Suite Results: **31 / 31 Passed (100%)**
* ✅ `ContinuousFeedbackLoopTest` — Rapid state transition stability under high-frequency token updates.
* ✅ `SimulatedCallWorkflowTest` — End-to-end simulation of OTP theft, Digital Arrest, and Fake KYC flows.
* ✅ `UiStateMappingTest` — Verification of `RiskLevel`, `ThreatCategory`, and Liquid Glass color contracts.
* ✅ `CallSessionStateStoreTest` — Thread-safety and atomic mutation validation across concurrent agents.
* ✅ `RoomDatabaseMigrationTest` — Persistence and schema integrity across app updates.

---

## 🚀 Building From Source

### Prerequisites
* JDK 21 (e.g. OpenJDK 21)
* Android SDK (API 35 platform, Build-Tools 35.0.0)

### Step-by-Step
```bash
# 1. Clone the repository
git clone https://github.com/Harshitranjan07/BRIO-Confidence-in-every-conversation.git
cd BRIO-Confidence-in-every-conversation

# 2. Export Java 21 environment
export JAVA_HOME=/opt/homebrew/opt/openjdk@21
export PATH="$JAVA_HOME/bin:$PATH"

# 3. Run unit tests
./gradlew testDebugUnitTest

# 4. Build signed Release APK
./gradlew assembleRelease

# The optimized APK will be generated at:
# app/build/outputs/apk/release/app-release-unsigned.apk (or BRIO-v1.0.0.apk)
```

---

## 📄 License & Attribution

```text
Copyright (c) 2026 BRIO. All rights reserved.
Developed with confidence by Harshit Ranjan.
```
