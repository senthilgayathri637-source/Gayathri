# ReachMe Store Compliance Package & Pre-Submission Checklists

**App Name:** ReachMe  
**Developer:** ReachMe Safety Technologies  
**Support Email:** `support@reachme-safety.example`  
**Android Package (`applicationId`):** `com.aistudio.reachme.vxkqzm`  
**Emergency Disclaimer:** *"ReachMe is not a replacement for official emergency services."*

> **Important Note on App Icon:** No icon image attachments were present in the prompt payload, so a custom **ReachMe** shield-and-signal-beacon icon was generated (`#0A4450` background, `#34D399` accent) and exported to all required Android adaptive/legacy densities and iOS `AppIcon.appiconset` sizes under `store_assets/`. You can replace `img_reachme_icon_*.jpg` and rerun the resize script if you prefer to substitute your own image files.

---

## 1. Compliance Implementation Summary

| Requirement | Status | Location |
|---|---|---|
| Consistent `"ReachMe"` branding | Done | `strings.xml`, `metadata.json`, `settings.gradle.kts`, Splash, Login, Legal, Web pages, Templates |
| Android Adaptive Icon (`mdpi`–`xxxhdpi`, round + Play 512px) | Done | `res/drawable/ic_launcher_*.xml`, `res/mipmap-*/*.png`, `store_assets/android/` |
| iOS AppIcon Set (`20`–`1024`, no alpha) + `Contents.json` | Done | `store_assets/ios/AppIcon.appiconset/` |
| Settings > `"Delete my ReachMe account"` (double confirmation + real wipe) | Done | `SettingsScreen.kt`, `ReachMeRepository.kt` |
| Public web `"ReachMe - Delete Account"` page (no install required) | Done | `compliance/web/delete-account.html` |
| Privacy Policy & Terms of Service (in-app + web + first-launch consent) | Done | `LegalScreens.kt`, `SplashConsentScreen.kt`, `compliance/web/` |
| Incremental permission reason dialogs (Notifications, Contacts, Location, Bluetooth) | Done | `ReachMeApp.kt`, `ReachMeComponents.kt` |
| Zero `READ_SMS`, `SEND_SMS`, `RECEIVE_SMS`, `CALL_LOG` permissions | Done | `AndroidManifest.xml`, `ReachMeBackendApi.kt` (Twilio/MSG91 HTTPS backend interface) |
| Foreground-only location; explicit SOS background consent modal | Done | `AndroidManifest.xml` (no `ACCESS_BACKGROUND_LOCATION`), `SettingsScreen.kt` |
| Typed foreground service (`connectedDevice`) + persistent notification | Done | `ReachMeMeshService.kt`, `ReachMeNotifications.kt` |
| TLS 1.2+ network security + AES-256-GCM encrypted stored payloads | Done | `res/xml/network_security_config.xml`, `ReachMeCrypto.kt` |
| Emergency disclaimer, Block, Report, Rate-limit (5/min), Queued-offline honesty | Done | `ReachMeComponents.kt`, `ContactsScreen.kt`, `ReachMeModels.kt`, `ActivityScreen.kt` |
| iOS `Info.plist` usage strings & `remote-notification` + `fetch` modes only | Done | `compliance/ios/Info.plist.snippet.xml` |

---

## 2. Google Play Console Pre-Submission Checklist

- [ ] **Host Public Web Pages over HTTPS:** Deploy `compliance/web/delete-account.html`, `privacy-policy.html`, and `terms-of-service.html` to your production HTTPS domain.
- [ ] **App Content > Privacy Policy:** Paste your hosted `privacy-policy.html` URL.
- [ ] **App Content > Account Deletion:** Paste your hosted `delete-account.html` URL (page names ReachMe, ReachMe Safety Technologies, deletion steps, and retention window).
- [ ] **App Content > Data Safety Sheet:** Fill using Section 5 below.
- [ ] **Foreground Service Declaration:** Declare `connectedDevice` strictly for user-initiated Nearby Mesh Relay (starts with visible notification and Stop button).
- [ ] **SMS & Call Log Declaration:** Not needed—ReachMe declares **zero** SMS/call-log permissions.
- [ ] **Background Location:** Not declared in base manifest (`ACCESS_BACKGROUND_LOCATION` omitted). Only add it in a future release if you submit Google Play's Background Location Declaration Form + demo video for SOS mode.
- [ ] **Store Listing:** Title `ReachMe` (7 chars, ≤30, no emojis/buzzwords like "Free" in the title itself). In the **full description**, state that ReachMe is free for everyone—just create a profile to access all features with no subscriptions or in-app purchases. Upload `store_assets/android/play_store_icon_512.png` and `store_assets/android/feature_graphic_1024x500.png`.
- [ ] **Pricing & Distribution:** Set app price to **Free** on Google Play and App Store Connect (no paywalls or ads).
- [ ] **Target API:** Configured in `app/build.gradle.kts` (`compileSdk = 37`, `targetSdk = 37`).
- [ ] **Final Publishing Step ($0 Free — No Payment Profile Needed):**
  1. Confirm ReachMe has zero billing SDK, zero ads, and zero IAP (no Merchant/Payments Profile needed).
  2. Export the `.apk` from AI Studio (or run `./gradlew :app:assembleRelease`) and share directly via GitHub Releases, Google Drive, or your website.
  3. Add your APK signing SHA-1 to Firebase Console so Google Sign-In works for everyone.
  - *Optional later (external store fees apply — not removable by code):* Google Play charges a $25 one-time registration fee (no Merchant/Payments Profile required for free apps with no IAP) and Apple charges $99/yr. For Play Store later, run `./gradlew :app:bundleRelease` with `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` to generate `app/build/outputs/bundle/release/app-release.aab`.

---

## 3. FCM High-Priority Push Setup (Android)

1. In Firebase Console (`gen-lang-client-0139210746`), enable **Firebase Cloud Messaging (V1 API)**.
2. Send urgent ReachMe alerts from your backend with:
   ```json
   {
     "message": {
       "token": "<DEVICE_FCM_TOKEN>",
       "android": {
         "priority": "HIGH",
         "notification": {
           "channel_id": "reachme_urgent_alerts",
           "title": "ReachMe Check-In",
           "body": "Trusted contact requested a ReachMe heartbeat."
         }
       },
       "apns": {
         "headers": { "apns-priority": "10" },
         "payload": { "aps": { "sound": "default", "content-available": 1 } }
       }
     }
   }
   ```
3. ReachMe already creates the `reachme_urgent_alerts` channel with `IMPORTANCE_HIGH` in `ReachMeNotifications.kt`.

---

## 4. Apple App Store Connect Checklist & Review Notes

- [ ] **Icons:** Copy `store_assets/ios/AppIcon.appiconset/` into your Xcode project's `Assets.xcassets`.
- [ ] **Background Modes:** Enable only **Remote notifications** and **Background fetch** (no audio/VoIP/location background abuse).
- [ ] **Usage Strings:** Copy all keys from `compliance/ios/Info.plist.snippet.xml` (every string explicitly names **ReachMe**).
- [ ] **Sign in with Apple (Guideline 4.8):** Because ReachMe uses Google Sign-In, enable the **Sign in with Apple** capability in Xcode and display it prominently on the iOS login screen alongside Google Sign-In.
- [ ] **Account Deletion (Guideline 5.1.1(v)):** Mirror Android's `Settings > "Delete my ReachMe account"` button on iOS.
- [ ] **App Privacy Sheet:** Complete using Section 5 below.

### App Review Notes Template (Paste into App Store Connect / Play Console)
> **ReachMe** helps users stay in touch with trusted contacts via online push alerts, offline queued messages, backend SMS/Voice fallback (Twilio/MSG91), situation modes, heartbeats, check-ins, and optional Bluetooth nearby relay.
> **Emergency Disclaimer:** ReachMe is not a replacement for official emergency services.
> **Permissions:** Notifications, Contacts, Foreground Location, and Bluetooth are requested incrementally with rationale screens. All core features work even if declined.
> **Demo Account for Review:**  
> - Sign-In: Create a dedicated test Google account (and Sign in with Apple test credential for iOS) before submission — e.g. `reviewer-demo@reachme-safety.example` / `[SET BEFORE SUBMISSION]`.  
> - Notes: Use Home > "Send ReachMe Check-In" with "Recipient phone switched off / offline" toggled on to verify honest queued-delivery states. Use Settings > "Delete my ReachMe account" to verify full deletion.

---

## 5. Data Safety (Play Console) & App Privacy (App Store Connect) Sheet

| Data Type | Collected | Shared w/ 3rd Parties | Ephemeral? | Required / Optional | Purpose | Encrypted in Transit & At Rest? |
|---|---|---|---|---|---|---|
| Name (Google Sign-In display name) | Yes | No | No | Required | Account management & app functionality | Yes (TLS 1.2+) |
| Email address | Yes | No | No | Required | Account sign-in & deletion verification | Yes (TLS 1.2+) |
| User ID (Firebase Auth UID) | Yes | No | No | Required | Account management & data isolation | Yes (TLS 1.2+) |
| Contacts (name, phone entered/picked) | Yes | Only to Twilio/MSG91 backend when user sends SMS/Voice fallback | No | Optional | Fallback chain alerts | Yes (TLS 1.2+) |
| In-app check-in messages & heartbeats | Yes | Only to recipients / fallback gateway | No | Optional | Core messaging & safety check-in | Yes (TLS 1.2+ & AES-256-GCM) |
| Approximate / Precise Location | Only if opted in | Only inside user-sent check-ins | No | Optional (Off by default) | Check-in location attachment | Yes (TLS 1.2+) |
| Safety reports & blocked IDs | Yes | No | No | Optional | Fraud/abuse prevention & safety | Yes (TLS 1.2+) |
| Advertising / Tracking ID | **No** | **No** | — | — | None (no ads or trackers) | — |

- **Data Encrypted in Transit?** **Yes** (`network_security_config.xml` forbids cleartext HTTP).
- **Can users request data deletion?** **Yes** (in-app `Settings > "Delete my ReachMe account"` + public web page `delete-account.html`).
- **Tracking (iOS ATT)?** **No** (`NSUserTrackingUsageDescription` states no cross-app tracking).

---

## 6. ReachMe Branded Notification, Email & SMS Templates

- **Push Notification:** `"ReachMe Check-In: [Name] checked in under [Mode] mode. ReachMe is not a replacement for official emergency services."`
- **Backend SMS Fallback (Twilio/MSG91):** `"ReachMe Alert from [Name]: [Message]. Queued if offline. Not a replacement for emergency services (911/112/999). Reply STOP to opt out."`
- **Backend Voice Fallback (Twilio/MSG91):** `"This is an automated ReachMe safety check-in from [Name]. [Name] asked to reach you under [Mode] mode. Note: ReachMe is not a replacement for official emergency services."`
- **Account Deletion Email Confirmation:** `"Subject: ReachMe - Your account has been deleted. Your ReachMe profile, trusted contacts, check-ins, and reports have been permanently removed."`
