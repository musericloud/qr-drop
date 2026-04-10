import UIKit

enum ClipboardService {
    static func read() -> String? {
        UIPasteboard.general.string
    }

    static func write(_ text: String) {
        UIPasteboard.general.string = text
    }
}
