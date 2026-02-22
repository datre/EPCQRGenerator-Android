# EPC QR Generator for Android

Generate EPC (European Payments Council) QR codes for SEPA Credit Transfers directly on your Android device. Scan the generated QR code with any modern banking app to pre-fill a SEPA payment — no typing of IBANs required.

## Features

- **Generate EPC QR codes** compliant with the EPC standard (version 002, UTF-8)
- **Simple form** — just IBAN, recipient name, optional amount and reference
- **Advanced settings** — BIC/SWIFT, purpose code, structured reference, beneficiary information
- **Share** the QR code as a composite image (QR + payment details) via any app
- **Copy EPC string** to clipboard for manual use or debugging
- **Save drafts** for recurring payments with folder organisation
- **Import from image** — scan any existing EPC QR code image to create a draft
- **26 languages** — the UI and all generated image labels adapt to the device language (bg, cs, da, de, el, en, es, et, fi, fr, ga, hr, hu, id, it, ko, lt, lv, mt, nl, pl, pt, ro, sk, sl, sv)
- **No internet required** — everything runs fully offline
- **No permissions required** — draft storage uses internal app storage; the image picker uses the system picker (no storage permission needed on Android 6+)

## Screenshots

*Coming soon*

## Requirements

| Tool | Minimum version |
|------|----------------|
| Android Studio | Ladybug (2024.2.1) or newer |
| Android Gradle Plugin | 8.7.0 |
| Kotlin | 2.0.21 |
| JDK | 11 |
| Android SDK | API 35 (compile & target) |
| Device / emulator | API 26 — Android 8.0 Oreo (minSdk) |

## Building

### 1. Clone the repository

```bash
git clone https://github.com/your-username/EPCQRGenerator-Android.git
cd EPCQRGenerator-Android
```

### 2. Open in Android Studio

Open the project root folder in **Android Studio Ladybug** or newer. Android Studio will sync Gradle automatically.

### 3. Run on a device or emulator

Select a device running Android 8.0+ and click **Run** (▶), or use the Gradle wrapper from the command line:

```bash
./gradlew installDebug
```

### 4. Build a release APK

```bash
./gradlew assembleRelease
```

The unsigned APK will be at `app/build/outputs/apk/release/app-release-unsigned.apk`.

To produce a signed APK for distribution, create a keystore and configure signing in `app/build.gradle.kts` or via `keystore.properties`.

## Architecture

The app is a single-module Jetpack Compose project with a straightforward layered structure:

```
app/src/main/java/com/epcqr/generator/
├── data/
│   ├── Models.kt             # PaymentDraft, DraftFolder data classes
│   ├── DraftRepository.kt    # Gson-based JSON persistence (internal storage)
│   └── DraftsViewModel.kt    # AndroidViewModel with mutableStateListOf
├── ui/
│   ├── screens/
│   │   ├── SimplePaymentScreen.kt   # Main create-payment form
│   │   ├── AdvancedPaymentScreen.kt # Extended EPC fields (BIC, purpose, …)
│   │   ├── QRCodeScreen.kt          # QR preview + share / copy actions
│   │   ├── DraftsScreen.kt          # Draft list with folders & import
│   │   ├── EditDraftScreen.kt       # Edit saved draft
│   │   └── MoveDraftScreen.kt       # Move draft to folder
│   └── theme/
│       ├── Color.kt
│       └── Theme.kt
├── utils/
│   ├── EPCQRCodeGenerator.kt  # EPC string builder, QR encoder/decoder, composite image
│   └── IBANValidator.kt       # Mod-97 IBAN validation and formatting
└── MainActivity.kt
```

**State management** — `DraftsViewModel` holds `mutableStateListOf` collections observed directly in Compose. No Flow or LiveData is used; recomposition is triggered automatically on list mutations.

**Persistence** — Drafts and folders are serialised to JSON files in the app's internal `filesDir` using Gson. No database dependency is needed at this scale.

**QR encoding/decoding** — [ZXing](https://github.com/zxing/zxing) `core` library handles both encoding (for display and sharing) and decoding (for importing from images).

**Composite image** — The shared image is rendered with Android `Canvas` / `Paint` at 2× pixel density and includes a blue header, the QR code, and a payment details table. All text is drawn using localised string resources so the image language matches the device locale.

## Key dependencies

| Library | Version | Purpose |
|---------|---------|---------|
| Jetpack Compose BOM | 2024.12.01 | UI toolkit |
| Material3 | (via BOM) | Design system |
| Navigation Compose | 2.8.5 | Screen navigation |
| Lifecycle / ViewModel | 2.8.7 | State management |
| ZXing core | 3.5.3 | QR code encode & decode |
| Gson | 2.11.0 | Draft JSON persistence |

## EPC QR code format

EPC QR codes encode a 12-line plain-text string:

```
BCD           ← Service Tag (always "BCD")
002           ← Version
1             ← Character set (1 = UTF-8)
SCT           ← Identification (SEPA Credit Transfer)
              ← BIC (optional since 2016)
Max Mustermann  ← Beneficiary name (max 70 chars)
DE89370400440532013000  ← IBAN (no spaces)
EUR12.50      ← Amount (EUR + value, or empty)
              ← Purpose code (optional, 4 chars)
              ← Structured reference (optional)
Invoice 12345 ← Unstructured remittance (max 140 chars)
              ← Beneficiary information (optional, max 70 chars)
```

See the [EPC QR Code Specification](https://www.europeanpaymentscouncil.eu/document-library/guidance-documents/quick-response-code-guidelines-enable-data-capture-initiation) for full details.

## License

GNU General Public License v3.0 — see [LICENSE](LICENSE) for details.
