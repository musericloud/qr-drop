import SwiftUI

struct MainView: View {
    @Environment(AppState.self) private var appState

    var body: some View {
        @Bindable var state = appState

        TabView(selection: $state.selectedTab) {
            QRGeneratorView()
                .tabItem {
                    Label("Generate", systemImage: "qrcode")
                }
                .tag(AppState.Tab.generate)

            QRScannerView()
                .tabItem {
                    Label("Scan", systemImage: "camera.viewfinder")
                }
                .tag(AppState.Tab.scan)
        }
    }
}
