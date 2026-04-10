import SwiftUI

struct QRScannerView: View {
    @Environment(AppState.self) private var appState
    @State private var scannedText: String = ""
    @State private var isScanning: Bool = false
    @State private var hasCopied: Bool = false

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                cameraSection
                resultSection
            }
            .navigationTitle("Scan QR")
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    if !scannedText.isEmpty {
                        Button("Rescan") {
                            scannedText = ""
                            hasCopied = false
                            isScanning = true
                        }
                    }
                }
            }
            .onAppear { isScanning = true }
            .onDisappear {
                isScanning = false
            }
        }
    }

    private var cameraSection: some View {
        ZStack {
            QRScannerCameraView(scannedCode: $scannedText, isScanning: $isScanning)
                .ignoresSafeArea(edges: .horizontal)

            if isScanning {
                RoundedRectangle(cornerRadius: 12)
                    .strokeBorder(.white.opacity(0.6), lineWidth: 2)
                    .frame(width: 220, height: 220)
            }
        }
        .frame(maxHeight: scannedText.isEmpty ? .infinity : 260)
        .clipped()
    }

    private var resultSection: some View {
        Group {
            if !scannedText.isEmpty {
                VStack(spacing: 16) {
                    GroupBox {
                        ScrollView {
                            Text(scannedText)
                                .frame(maxWidth: .infinity, alignment: .leading)
                                .textSelection(.enabled)
                        }
                        .frame(maxHeight: 160)
                    } label: {
                        Label("Scanned Text", systemImage: "text.magnifyingglass")
                    }

                    Button {
                        ClipboardService.write(scannedText)
                        hasCopied = true
                        DispatchQueue.main.asyncAfter(deadline: .now() + 2) {
                            hasCopied = false
                        }
                    } label: {
                        Label(
                            hasCopied ? "Copied!" : "Copy to Clipboard",
                            systemImage: hasCopied ? "checkmark" : "doc.on.doc"
                        )
                        .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.borderedProminent)
                    .sensoryFeedback(.success, trigger: hasCopied)
                }
                .padding()
                .transition(.move(edge: .bottom).combined(with: .opacity))
            }
        }
        .animation(.easeInOut(duration: 0.3), value: scannedText.isEmpty)
    }
}
