import SwiftUI

/// Opens the game in a full-screen window so Compose can apply its safe area once.
///
/// - Author: Stefan Bayne
/// - Since: 2026-11-27
@main
struct FloridaClassicApp: App {
    var body: some Scene {
        WindowGroup {
            ContentView()
                .ignoresSafeArea()
        }
    }
}
