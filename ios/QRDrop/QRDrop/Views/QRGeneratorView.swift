import SwiftUI

struct QRGeneratorView: View {
    @Environment(AppState.self) private var appState
    @State private var qrImage: UIImage?
    @State private var inputText: String = ""

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 24) {
                    clipboardSection
                    qrCodeSection
                }
                .padding()
            }
            .navigationTitle("Generate QR")
        }
    }

    private var clipboardSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Label("Clipboard Text", systemImage: "doc.on.clipboard")
                .font(.headline)

            TextEditor(text: $inputText)
                .frame(minHeight: 80)
                .padding(8)
                .background(.fill.tertiary)
                .clipShape(RoundedRectangle(cornerRadius: 8))

            HStack {
                Button("Paste from Clipboard") {
                    if let text = ClipboardService.read() {
                        inputText = text
                    }
                }
                .buttonStyle(.bordered)

                Spacer()

                Button("Generate") {
                    qrImage = QRGeneratorService.generate(from: inputText)
                }
                .buttonStyle(.borderedProminent)
                .disabled(inputText.isEmpty)
            }
        }
    }

    private var qrCodeSection: some View {
        Group {
            if let qrImage {
                VStack(spacing: 12) {
                    Image(uiImage: qrImage)
                        .interpolation(.none)
                        .resizable()
                        .scaledToFit()
                        .frame(maxWidth: 280, maxHeight: 280)
                        .padding()
                        .background(.white)
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                        .shadow(radius: 4)

                    Text("\(inputText.count) characters encoded")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
            } else {
                ContentUnavailableView(
                    "No QR Code",
                    systemImage: "qrcode",
                    description: Text("Paste or type text above, then tap Generate.")
                )
            }
        }
    }
}
