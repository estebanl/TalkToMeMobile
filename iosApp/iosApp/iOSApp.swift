import SwiftUI

@main
struct iOSApp: App {
    
    // Register app delegate for push notifications
    @UIApplicationDelegateAdaptor(AppDelegate.self) var delegate

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}