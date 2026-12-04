import SwiftUI

/// Opens the game in a full-screen window so Compose can apply its safe area once.
@main
struct NeonArenaApp: App {
    var body: some Scene {
        WindowGroup {
            ContentView()
                .ignoresSafeArea()
        }
    }
}
