# QR Drop — Design Notes

## Project Goal

Build a minimal, offline-first utility app that lets users transfer clipboard text between two phones by generating and scanning QR codes. No accounts, no servers, no internet connection required.

## MVP Scope

The first working version focuses on:

- **Read clipboard:** Access the device clipboard and display the current text content.
- **Generate QR code:** Encode the clipboard text into a QR code displayed on screen.
- **Scan QR code:** Use the device camera to scan a QR code and extract the encoded text.
- **Copy to clipboard:** One-tap copy of scanned text to the device clipboard.
- **Text only:** Only plain text is supported; no images, files, or rich text.

## Non-Goals

The following are explicitly out of scope for the MVP:

- Image or file transfer
- Rich text or HTML content
- User accounts or authentication
- Cloud storage or server-side sync
- End-to-end encryption (QR codes are inherently visible)
- Cross-platform frameworks (Flutter, React Native, etc.)
- Multi-QR or chunked encoding for large payloads

## Architecture

Both platforms follow a similar layered structure:

```
┌─────────────────────────────────┐
│           UI / Screens          │  SwiftUI Views / Compose Screens
├─────────────────────────────────┤
│            Services             │  Clipboard, QR Gen, QR Scan
├─────────────────────────────────┤
│          Models / State         │  App state, data types
└─────────────────────────────────┘
```

### iOS

| Layer    | Implementation                              |
|----------|---------------------------------------------|
| UI       | SwiftUI views with `@Observable` state      |
| QR Gen   | CoreImage `CIQRCodeGenerator` filter        |
| QR Scan  | AVFoundation `AVCaptureSession` (TODO)      |
| Clipboard| `UIPasteboard.general`                      |

### Android

| Layer    | Implementation                              |
|----------|---------------------------------------------|
| UI       | Jetpack Compose + Material 3                |
| QR Gen   | ZXing `BarcodeEncoder`                      |
| QR Scan  | CameraX + ML Kit Barcode Scanning (TODO)    |
| Clipboard| `android.content.ClipboardManager`          |

## QR Code Constraints

- Standard QR codes can hold up to ~4,296 alphanumeric characters or ~2,953 bytes in binary mode.
- For the MVP, we assume text fits within a single QR code. Large text handling (chunking, compression) is deferred.
- Error correction level: M (15% recovery) is a reasonable default.

## Future Expansion Ideas

- **Scan history:** Keep a timestamped log of scanned texts with swipe-to-delete.
- **Auto-copy on scan:** Optional toggle to immediately copy scanned text to clipboard.
- **Text size indicator:** Show character count and warn when approaching QR capacity limits.
- **Share sheet integration:** Accept text from other apps via the system share sheet.
- **LAN transfer:** Fall back to local network transfer for payloads exceeding QR capacity.
- **Widget:** Home screen widget showing a QR code of the current clipboard.
- **Dark mode:** Ensure QR codes remain scannable on dark backgrounds (white quiet zone).
- **Haptic feedback:** Vibrate on successful scan.
