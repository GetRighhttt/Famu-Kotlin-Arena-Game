import SwiftUI
import UIKit
import FloridaClassicShared

/// Hosts the Kotlin game controller. Compose owns screen updates.
///
/// - Author: Stefan Bayne
/// - Since: 2026-11-27
struct ContentView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
