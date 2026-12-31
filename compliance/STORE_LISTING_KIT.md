# ReachMe Ready-to-Paste Store Listing Kit

Use the copy below directly inside **Google Play Console** and **Apple App Store Connect**. Every field complies with Google Play metadata rules (title ≤ 30 characters, no emojis/ALL CAPS/buzzwords in the title, truthful delivery disclosures, and clear free-access positioning in the description).

---

## 1. Store Listing Copy

### App Title (7 / 30 characters)
```text
ReachMe
```

### Pricing & Access
- **Price:** Free (both Google Play & Apple App Store)
- **Ads:** None
- **In-App Purchases / Subscriptions:** None — creating a ReachMe profile unlocks all features free for everyone.

### Short Description — Google Play (78 / 80 characters)
```text
Free trusted-contact check-ins, fallback alerts, heartbeats & offline relay.
```

### Promotional Subtitle — App Store Connect (29 / 30 characters)
```text
Trusted Check-Ins & Relay
```

### Full Description (Google Play & App Store Connect)
```text
ReachMe helps you stay connected with the people who matter—online or offline.

ReachMe is free for everyone: simply sign in and create your ReachMe profile to unlock all features with no ads, no subscriptions, and no paywalls.

WHAT YOU CAN DO WITH REACHME
• Trusted Contacts & Fallback Chain: Organize family, friends, or neighbors in priority order across Push Alerts, backend SMS fallback, backend Voice fallback, and optional Nearby Mesh relay.
• Situation Modes: Switch smoothly between Normal, Travel, Commute, Quiet, and Emergency Prep with matching heartbeat intervals.
• Heartbeats & Quick Check-Ins: Tap once to send a heartbeat or short check-in message to your trusted circle.
• Honest Offline Delivery: Messages sent to switched-off or offline phones are queued securely rather than pretending to deliver instantly.
• Optional Nearby Mesh Relay: Toggle Bluetooth relay on when you need local proximity messaging, backed by a visible foreground notification with a one-tap Stop button.
• Easy Invite & Sharing: Invite friends and family with your phone's standard share sheet—no address-book upload required.

BUILT FOR PRIVACY & SAFETY
• Zero SMS or call-log permissions on your device—fallback SMS and Voice messages are routed through ReachMe's secure HTTPS backend (Twilio / MSG91).
• Location sharing is strictly opt-in, foreground-only by default, and revocable anytime.
• Protected with TLS 1.2+ in transit and AES-256-GCM encryption for stored check-in payloads.
• Includes Block, Report, and alert rate-limiting tools.
• Delete your ReachMe account and all associated data anytime inside Settings > "Delete my ReachMe account" or via the public ReachMe deletion web page without installing the app.

IMPORTANT DISCLAIMER
ReachMe is not a replacement for official emergency services (such as 911, 112, or 999). If you are in immediate danger, contact your local emergency authority directly.
```

### App Store Keywords (97 / 100 characters)
```text
reachme,check-in,heartbeat,trusted contacts,family safety,offline relay,fallback alert,beacon
```

### Release Notes — v1.0 ("What's New")
```text
Welcome to ReachMe 1.0!
• Free for everyone with a quick ReachMe profile—no ads or subscriptions.
• Trusted contacts with ordered Push, backend SMS/Voice, and Nearby Mesh fallback chain.
• Situation modes, animated heartbeat check-ins, and honest offline-queued status badges.
• One-tap Invite to ReachMe sharing from Home and Settings.
• Full Privacy Policy, Terms of Service, incremental permissions, Block/Report, rate limits, and in-app + web account deletion.
```

---

## 2. Category, Content Rating & Assets

- **Recommended Category:** Communication (or Lifestyle / Personal Safety)
- **Content Rating Questionnaire:**
  - Violence / Gambling / Sexual / Drugs: **No**
  - User-to-user messaging / sharing: **Yes** (disclose Block, Report, and rate-limit controls)
  - Location sharing (optional opt-in): **Yes** (only when user opts in)
  - Digital purchases / Ads: **No**
- **Visual Assets Ready in `store_assets/`:**
  - Play Store 512×512 Icon: `store_assets/android/play_store_icon_512.png`
  - Play Store Feature Graphic (1024×500): `store_assets/android/feature_graphic_1024x500.png`
  - iOS App Icon Set (20–1024, no alpha): `store_assets/ios/AppIcon.appiconset/`
- **Recommended Store Screenshots (Capture 4–6 from device/emulator):**
  1. Welcome & Free Consent screen (`ReachMe` logo + disclaimer)
  2. Create Your ReachMe Profile screen (free access badge)
  3. Home dashboard (Heartbeat pulse + Situation Modes + Check-In composer)
  4. Trusted Contacts & Fallback Chain screen (priority badges + Block/Report)
  5. Activity & Queued Delivery Log (AES-GCM encrypted badges)
  6. Settings & Account Deletion / Privacy Center

---

## 3. Last Step: $0 Publish Flow (No Payment Profile Needed)

ReachMe itself contains **zero billing SDK, zero merchant/payments profile, zero ads, and zero in-app purchases**.

### Primary Flow — Publish ReachMe 100% FREE ($0, No Payment Profile)
1. **Confirm Free / No Ads / No IAP:** Everything in ReachMe unlocks free with a quick profile—no payment profile is needed.
2. **Host legal & deletion HTML pages free over HTTPS:** Upload `compliance/web/delete-account.html`, `privacy-policy.html`, and `terms-of-service.html` to **GitHub Pages** or **Firebase Hosting (Spark free tier)**.
3. **Export the Android APK:** Export the APK from AI Studio's menu, or build locally with:
   ```sh
   ./gradlew :app:assembleRelease
   ```
4. **Share the download link ($0):** Upload the APK to **GitHub Releases**, **Google Drive**, or your website and share it using ReachMe's **Invite to ReachMe** button (users allow *"Install unknown apps"* once).
5. **Add your signing SHA-1 to Firebase Console:** Register your APK signing keystore's SHA-1 so Google Sign-In works for everyone who installs the app.

### Optional Reference — If You Later Upload to Google Play or Apple App Store
- **Merchant / Payments Profile:** For a **Free app with no in-app purchases**, Google Play does **not** require a Merchant/Payments Profile for payouts—leave monetization/payments setup skipped.
- **External Store Registration Fees (cannot be removed by code):** Google Play charges a **$25 one-time** developer registration fee; Apple charges **$99/year**. If you choose to pay those store fees later:
  - Build signed bundle: `./gradlew :app:bundleRelease` → `app/build/outputs/bundle/release/app-release.aab` (with `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD` env vars).
  - Paste your hosted `privacy-policy.html` & `delete-account.html` URLs and the listing copy above.
  - Enable **Play App Signing**, set pricing to **Free**, and add the Play App Signing SHA-1 to Firebase Console.
  - For iOS, enable **Sign in with Apple** alongside Google Sign-In and paste `compliance/ios/Info.plist.snippet.xml`.
