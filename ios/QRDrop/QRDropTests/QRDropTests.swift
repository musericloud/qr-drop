import Testing
@testable import QRDrop

@Test func qrGenerationFromText() {
    let image = QRGeneratorService.generate(from: "Hello, QR Drop!")
    #expect(image != nil, "QR code image should be generated from valid text")
}

@Test func qrGenerationFromEmptyString() {
    let image = QRGeneratorService.generate(from: "")
    #expect(image == nil, "Empty string should not produce a QR code")
}

@Test func appStateDefaults() {
    let state = AppState()
    #expect(state.clipboardText.isEmpty)
    #expect(state.scannedText.isEmpty)
    #expect(state.selectedTab == .generate)
}
