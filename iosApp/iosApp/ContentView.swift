import SwiftUI
import UIKit
import NeonShared

/// Hosts the Kotlin game controller. Compose owns screen updates.
struct ContentView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
