# QR Drop

> Share clipboard text between phones using QR codes.

QR Drop is a lightweight mobile utility for transferring clipboard text between two phones. Copy text on one device, generate a QR code, scan it on the other device, and paste — no accounts, no cloud, no internet required.

## Features

- Read clipboard text and encode it as a QR code
- Scan a QR code via camera to extract text content
- One-tap copy of scanned results to clipboard
- Works entirely offline — peer-to-peer via camera
- Native implementations for both iOS and Android

## Usage Flow

```
Phone A                          Phone B
┌─────────────────┐              ┌─────────────────┐
│ 1. Copy text    │              │                  │
│ 2. Open QR Drop │              │ 4. Open QR Drop  │
│ 3. Show QR code │──── scan ───▶│ 5. Scan QR code  │
│                 │              │ 6. Copy to clip   │
└─────────────────┘              └─────────────────┘
```

## Repository Structure

```
qr-drop/
├── README.md
├── LICENSE
├── .gitignore
├── docs/                      Project documentation
│   ├── notes.md
│   └── screenshots/
├── scripts/                   Build utilities
│   └── generate_icon.py
├── ios/                       iOS app (Swift / SwiftUI)
│   └── QRDrop/
│       ├── project.yml        XcodeGen spec
│       ├── QRDrop/
│       │   ├── Views/         SwiftUI screens
│       │   ├── Services/      Clipboard, QR gen, QR scan
│       │   └── Models/        App state
│       └── QRDropTests/
└── android/                   Android app (Kotlin / Compose)
    └── QRDrop/
        └── app/src/main/
            └── java/.../
                ├── ui/screens/    Compose screens
                ├── services/      Clipboard, QR gen, QR scan
                └── models/        App state
```

## Platform Details

### iOS

| | |
|---|---|
| **Language** | Swift 6 |
| **UI** | SwiftUI |
| **Min Target** | iOS 17.0 |
| **Bundle ID** | `com.musericloud.qrdrop` |
| **QR Generation** | CoreImage `CIQRCodeGenerator` |
| **QR Scanning** | AVFoundation `AVCaptureMetadataOutput` |

### Android

| | |
|---|---|
| **Language** | Kotlin |
| **UI** | Jetpack Compose + Material 3 |
| **Min SDK** | API 26 (Android 8.0) |
| **Package** | `com.musericloud.qrdrop` |
| **QR Generation** | ZXing |
| **QR Scanning** | CameraX + ML Kit Barcode Scanning |

## Building & Running

### iOS

Requires [XcodeGen](https://github.com/yonaskolb/XcodeGen) and Xcode.

```bash
cd ios/QRDrop
xcodegen generate
open QRDrop.xcodeproj
```

Build and run on a simulator or device from Xcode. Camera scanning requires a physical device.

### Android

#### Option A — Android Studio

Open `android/QRDrop/` in Android Studio. The IDE will handle Gradle sync and dependencies automatically.

#### Option B — Command line (minimal setup)

```bash
# Install JDK 17 and Android command-line tools
brew install openjdk@17
brew install --cask android-commandlinetools

# Set environment variables
export JAVA_HOME="/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home"
export ANDROID_HOME="/opt/homebrew/share/android-commandlinetools"

# Install SDK components
sdkmanager --sdk_root="$ANDROID_HOME" "platforms;android-35" "build-tools;35.0.0" "platform-tools"

# Build
cd android/QRDrop
./gradlew assembleDebug

# Install to connected device
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Development Status

**Stage: MVP**

Core features are implemented and working on both platforms.

- [x] Project structure and build configuration
- [x] Clipboard text reading
- [x] QR code generation from text
- [x] QR code scanning via camera
- [x] Copy scanned result to clipboard
- [x] App icon

### Roadmap

- Scan history with timestamps
- Auto-copy toggle on scan
- Text length indicator and QR capacity warning
- Share sheet / system share integration
- Dark mode polish
- LAN-based transfer for large text payloads
- Home screen widget

## License

[MIT](LICENSE)
