# Push Notifications Setup (iOS) 🔔

This document explains how to resolve the runtime error:

> Error in application:didFailToRegisterForRemoteNotificationsWithError: no valid “aps-environment” entitlement string found for application

This error usually means the app was signed with a provisioning profile that does not include the Push Notifications entitlement for the App ID.

## Quick diagnosis
- The repository already contains an entitlements file: `iosApp/iosApp/iosApp.entitlements` with:

```xml
<key>aps-environment</key>
<string>development</string>
```

- If you still see the runtime error, the provisioning profile used to sign the app does not contain the Push Notifications capability for the app's bundle identifier.

## Steps to fix
1. Open Apple Developer portal (https://developer.apple.com/account).
2. Go to `Certificates, Identifiers & Profiles` → `Identifiers` and select the App ID that matches the app's bundle identifier (e.g., `com.estebanl.notifications`).
3. Under Capabilities, ensure **Push Notifications** is enabled for that App ID. If it isn't, enable it and follow the steps to configure the Service ID / key if required.
4. Regenerate the provisioning profile(s) that you use to sign the app (Development / Distribution) so they include the Push Notifications entitlement. Download and install them locally (or use Xcode's automatic signing).
5. In Xcode:
   - Select the project target → Signing & Capabilities.
   - Ensure the correct Team is selected and that **Push Notifications** appears as an enabled capability.
   - Verify the entitlements file is linked (Signing & Capabilities will show `aps-environment` in entitlements).
6. Rebuild and run the app on a device. The app should now successfully register for remote notifications.

## How to verify entitlements in a built app
- Build an archive (or run on device) and export the `.app` bundle.
- Run:

```bash
codesign -d --entitlements :- /path/to/YourApp.app
```

You should see an `aps-environment` key with `development` (or `production`) depending on the profile.

## Firebase / APNs
If you use Firebase Cloud Messaging (FCM), also ensure one of the following is uploaded in the Firebase Console for your project:
- APNs Auth Key (.p8) with key ID, or
- APNs certificate (p12) for the appropriate environment

## Notes
- Use `development` for debugging builds and `production` for App Store / distribution builds.
- If you prefer, enable Xcode Automatic Signing and let Xcode manage capabilities and provisioning profiles for your selected Team.

---
If you want, I can also add an automated verification script to check the signed app's entitlements after building and add a CI step that fails the build when `aps-environment` is missing. Would you like that?"}ANSWER