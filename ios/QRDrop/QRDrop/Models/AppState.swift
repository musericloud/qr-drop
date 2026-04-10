import SwiftUI

@Observable
final class AppState {
    var clipboardText: String = ""
    var scannedText: String = ""
    var selectedTab: Tab = .generate

    enum Tab: Hashable {
        case generate
        case scan
    }
}
